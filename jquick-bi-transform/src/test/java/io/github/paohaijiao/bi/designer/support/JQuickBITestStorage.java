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
package io.github.paohaijiao.bi.designer.support;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试用内存存储。
 */
@Priority(100)
public final class JQuickBITestStorage implements JQuickStorage {

    private final Map<String, Map<String, Map<String, Object>>> namespaces =
            new LinkedHashMap<String, Map<String, Map<String, Object>>>();

    private String backup;

    @Override
    public String getBackendType() {
        return "designer-test-memory";
    }

    @Override
    public void save(String namespace, String key, Map<String, Object> document) {
        require(namespace, key);
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "文档不能为 null");
        }
        Map<String, Map<String, Object>> bucket = namespaces.get(namespace);
        if (bucket == null) {
            bucket = new LinkedHashMap<String, Map<String, Object>>();
            namespaces.put(namespace, bucket);
        }
        bucket.put(key, new LinkedHashMap<String, Object>(document));
    }

    @Override
    public Map<String, Object> load(String namespace, String key) {
        require(namespace, key);
        Map<String, Map<String, Object>> bucket = namespaces.get(namespace);
        Map<String, Object> document = bucket == null ? null : bucket.get(key);
        return document == null ? null : Collections.unmodifiableMap(document);
    }

    @Override
    public void delete(String namespace, String key) {
        require(namespace, key);
        Map<String, Map<String, Object>> bucket = namespaces.get(namespace);
        if (bucket != null) {
            bucket.remove(key);
        }
    }

    @Override
    public boolean exists(String namespace, String key) {
        return load(namespace, key) != null;
    }

    @Override
    public List<String> list(String namespace) {
        Map<String, Map<String, Object>> bucket = namespaces.get(namespace);
        return bucket == null ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(bucket.keySet()));
    }

    @Override
    public String backup() {
        backup = JQuickJsonUtils.toJson(namespaces);
        return backup;
    }

    @Override
    public void restore(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "备份内容不能为空");
        }
        backup = value;
    }

    private static void require(String namespace, String key) {
        if (namespace == null || namespace.trim().isEmpty()
                || key == null || key.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "命名空间与文档键不能为空");
        }
    }
}
