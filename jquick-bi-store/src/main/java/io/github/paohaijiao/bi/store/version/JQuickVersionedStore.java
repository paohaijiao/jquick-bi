/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.paohaijiao.bi.store.version;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentCodec;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentValidator;
import io.github.paohaijiao.bi.store.storage.JQuickStoreKeys;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于 JQuickStorage 的版本、发布与回滚管理。文档按 id + version 保存。
 */
public final class JQuickVersionedStore {

    private final JQuickStorage storage;

    private final JQuickDocumentPolicy policy;

    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<String, Object>();

    /**
     * 使用默认文档校验创建版本存储
     */
    public JQuickVersionedStore(JQuickStorage storage) {
        this(storage, new JQuickDefaultDocumentPolicy());
    }

    /**
     * 使用自定义校验策略创建版本存储
     */
    public JQuickVersionedStore(JQuickStorage storage, JQuickDocumentPolicy policy) {
        if (storage == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "底层存储不能为 null");
        }
        if (policy == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "文档校验策略不能为 null");
        }
        this.storage = storage;
        this.policy = policy;
    }

    /**
     * 保存新版本
     */
    public long save(String namespace, String id, long version,
                     Map<String, Object> document, Long expectedVersion) {
        policy.validate(namespace, id, version, document, storage);
        synchronized (lock(namespace, id)) {
            Map<String, Object> meta = readMeta(namespace, id);
            long current = meta == null ? 0 : number(meta.get("currentVersion"));
            if (expectedVersion != null && current != expectedVersion.longValue()) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_VERSION_CONFLICT, "文档 " + id + " 当前版本为 " + current + "，期望版本为 " + expectedVersion);
            }
            if (version <= current) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_VERSION_CONFLICT, "版本 " + version + " 不大于当前版本 " + current);
            }
            storage.save(namespace, JQuickStoreKeys.versionKey(id, version), document);
            Map<String, Object> next = meta == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(meta);
            List<Long> versions = versions(next);
            versions.add(version);
            Collections.sort(versions);
            next.put("id", id);
            next.put("currentVersion", version);
            next.put("versions", versions);
            if (!next.containsKey("publishedVersion")) {
                next.put("publishedVersion", 0L);
            }
            next.put("updatedAt", System.currentTimeMillis());
            storage.save(namespace, JQuickStoreKeys.metaKey(id), next);
            return version;
        }
    }

    /**
     * 读取指定版本
     */
    public Map<String, Object> load(String namespace, String id, long version) {
        JQuickDocumentValidator.validateVersion(version);
        Map<String, Object> document = storage.load(namespace, JQuickStoreKeys.versionKey(id, version));
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "文档版本不存在: " + namespace + "/" + id + "@v" + version);
        }
        return document;
    }

    /**
     * 读取当前版本
     */
    public Map<String, Object> loadCurrent(String namespace, String id) {
        Map<String, Object> meta = readMeta(namespace, id);
        if (meta == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "文档不存在: " + namespace + "/" + id);
        }
        return load(namespace, id, number(meta.get("currentVersion")));
    }

    /**
     * 返回版本元信息
     */
    public Map<String, Object> info(String namespace, String id) {
        return readMeta(namespace, id);
    }

    /**
     * 返回全部版本
     */
    public List<Long> versions(String namespace, String id) {
        Map<String, Object> meta = readMeta(namespace, id);
        return meta == null ? Collections.<Long>emptyList() : Collections.unmodifiableList(versions(meta));
    }

    /**
     * 标记发布版本
     */
    public void publish(String namespace, String id, long version) {
        JQuickDocumentValidator.validateVersion(version);
        synchronized (lock(namespace, id)) {
            Map<String, Object> meta = readMeta(namespace, id);
            if (meta == null || !versions(meta).contains(version)) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "待发布版本不存在: " + id + "@v" + version);
            }
            meta.put("publishedVersion", version);
            meta.put("updatedAt", System.currentTimeMillis());
            storage.save(namespace, JQuickStoreKeys.metaKey(id), meta);
        }
    }

    /**
     * 返回已发布版本号。
     *
     * @param namespace 命名空间
     * @param id        文档标识
     * @return 已发布版本号；未发布返回 null
     */
    public Long publishedVersion(String namespace, String id) {
        Map<String, Object> meta = readMeta(namespace, id);
        if (meta == null) {
            return null;
        }
        long version = number(meta.get("publishedVersion"));
        return version == 0 ? null : version;
    }

    /**
     * 回滚目标版本，将内容保存为新版本
     */
    public Map<String, Object> rollback(String namespace, String id, long targetVersion, long newVersion, Long expectedVersion) {
        synchronized (lock(namespace, id)) {
            Map<String, Object> source = load(namespace, id, targetVersion);
            Map<String, Object> restored = JQuickDocumentCodec.copy(source);
            save(namespace, id, newVersion, restored, expectedVersion);
            return restored;
        }
    }

    private Map<String, Object> readMeta(String namespace, String id) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        JQuickStoreKeys.validate(id, "文档标识");
        Map<String, Object> meta = storage.load(namespace, JQuickStoreKeys.metaKey(id));
        return meta == null ? null : new LinkedHashMap<String, Object>(meta);
    }

    @SuppressWarnings("unchecked")
    private List<Long> versions(Map<String, Object> meta) {
        Object value = meta.get("versions");
        List<Long> result = new ArrayList<Long>();
        if (value instanceof List<?>) {
            for (Object item : (List<Object>) value) {
                if (item instanceof Number) {
                    result.add(((Number) item).longValue());
                }
            }
        }
        return result;
    }

    private long number(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    private Object lock(String namespace, String id) {
        String key = JQuickStoreKeys.encode(namespace) + ":" + JQuickStoreKeys.encode(id);
        Object lock = locks.get(key);
        if (lock == null) {
            Object created = new Object();
            Object existing = locks.putIfAbsent(key, created);
            lock = existing == null ? created : existing;
        }
        return lock;
    }
}
