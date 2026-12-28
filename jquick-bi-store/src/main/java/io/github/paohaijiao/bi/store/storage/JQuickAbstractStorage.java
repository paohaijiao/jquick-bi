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
package io.github.paohaijiao.bi.store.storage;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 存储实现公共基类。统一处理参数校验、读写锁、文档拷贝与备份格式。
 */
public abstract class JQuickAbstractStorage implements JQuickStorage {

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    @Override
    public final void save(String namespace, String key, Map<String, Object> document) {
        JQuickDocumentValidator.validate(namespace, key, document);
        Map<String, Object> copy = JQuickDocumentCodec.copy(document);
        lock.writeLock().lock();
        try {
            doSave(namespace, key, copy);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public final Map<String, Object> load(String namespace, String key) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        JQuickStoreKeys.validate(key, "文档键");
        lock.readLock().lock();
        try {
            return JQuickDocumentCodec.copy(doLoad(namespace, key));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public final void delete(String namespace, String key) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        JQuickStoreKeys.validate(key, "文档键");
        lock.writeLock().lock();
        try {
            doDelete(namespace, key);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public final boolean exists(String namespace, String key) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        JQuickStoreKeys.validate(key, "文档键");
        lock.readLock().lock();
        try {
            return doExists(namespace, key);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public final List<String> list(String namespace) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        lock.readLock().lock();
        try {
            List<String> keys = doList(namespace);
            return keys == null ? Collections.<String>emptyList()
                    : Collections.unmodifiableList(new ArrayList<String>(keys));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public final String backup() {
        lock.readLock().lock();
        try {
            List<JQuickStoreBackup.Entry> entries = new ArrayList<JQuickStoreBackup.Entry>();
            Map<String, List<String>> namespaces = doNamespaces();
            List<String> sortedNamespaces = new ArrayList<String>(namespaces.keySet());
            Collections.sort(sortedNamespaces);
            for (String namespace : sortedNamespaces) {
                List<String> keys = new ArrayList<String>(namespaces.get(namespace));
                Collections.sort(keys);
                for (String key : keys) {
                    Map<String, Object> content = doLoad(namespace, key);
                    if (content != null) {
                        entries.add(JQuickStoreBackup.entry(namespace, key, content));
                    }
                }
            }
            return JQuickJsonUtils.toJson(new JQuickStoreBackup(entries));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public final void restore(String backup) {
        if (backup == null || backup.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "备份内容不能为空");
        }
        JQuickStoreBackup parsed;
        try {
            parsed = JQuickJsonUtils.fromJson(backup, JQuickStoreBackup.class);
        } catch (RuntimeException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份内容解析失败: " + failure.getMessage(), failure);
        }
        JQuickStoreBackup.validate(parsed);
        List<JQuickStoreBackup.Entry> normalized = new ArrayList<JQuickStoreBackup.Entry>();
        for (JQuickStoreBackup.Entry source : parsed.getEntries()) {
            JQuickStoreBackup.Entry entry = new JQuickStoreBackup.Entry();
            entry.setNamespace(source.getNamespace());
            entry.setKey(source.getKey());
            entry.setContent(JQuickDocumentCodec.copy(source.getContent()));
            normalized.add(entry);
        }
        lock.writeLock().lock();
        try {
            doReplaceAll(normalized);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 返回后端类型标识
     */
    protected abstract String backendType();

    /**
     * 写入文档。
     */
    protected abstract void doSave(String namespace, String key, Map<String, Object> document);

    /**
     * 读取文档
     */
    protected abstract Map<String, Object> doLoad(String namespace, String key);

    /**
     * 删除文档
     */
    protected abstract void doDelete(String namespace, String key);

    /**
     * 判断文档存在
     */
    protected abstract boolean doExists(String namespace, String key);

    /**
     * 列出命名空间下的键
     */
    protected abstract List<String> doList(String namespace);

    /**
     * 返回全部命名空间与键。
     */
    protected abstract Map<String, List<String>> doNamespaces();

    /**
     * 原子替换全部存储内容
     */
    protected abstract void doReplaceAll(List<JQuickStoreBackup.Entry> entries);

    @Override
    public final String getBackendType() {
        return backendType();
    }

    /**
     * 构造全量索引
     */
    protected Map<String, List<String>> sortedIndex(Map<String, List<String>> source) {
        Map<String, List<String>> result = new LinkedHashMap<String, List<String>>();
        if (source == null) {
            return result;
        }
        List<String> namespaces = new ArrayList<String>(source.keySet());
        Collections.sort(namespaces);
        for (String namespace : namespaces) {
            List<String> keys = new ArrayList<String>(source.get(namespace));
            Collections.sort(keys);
            result.put(namespace, keys);
        }
        return result;
    }
}
