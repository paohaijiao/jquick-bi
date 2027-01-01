/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.query.cache;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryCache;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 进程内查询缓存，按访问顺序淘汰，支持容量上限与过期时间。
 */
public class JQuickBIInMemoryQueryCache implements JQuickQueryCache {

    private static final int DEFAULT_CAPACITY = 256;

    private final int capacity;

    private final LinkedHashMap<String, Entry> entries = new LinkedHashMap<String, Entry>(16, 0.75f, true);

    public JQuickBIInMemoryQueryCache() {
        this(DEFAULT_CAPACITY);
    }

    public JQuickBIInMemoryQueryCache(int capacity) {
        if (capacity < 1) {
            throw JQuickBIException.of(JQuickErrorCode.CACHE_UNAVAILABLE, "缓存容量必须大于 0");
        }
        this.capacity = capacity;
    }

    @Override
    public String getId() {
        return "query.inMemory";
    }

    @Override
    public synchronized JQuickBIDataSet get(String key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.expiresAt > 0 && System.currentTimeMillis() > entry.expiresAt) {
            entries.remove(key);
            return null;
        }
        return entry.dataSet.immutableView();
    }

    @Override
    public synchronized void put(String key, JQuickBIDataSet dataSet, long ttlMillis) {
        if (key == null || key.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CACHE_UNAVAILABLE, "缓存键不能为空");
        }
        if (dataSet == null) {
            throw JQuickBIException.of(JQuickErrorCode.CACHE_UNAVAILABLE, "缓存数据集不能为 null");
        }
        long expiresAt = ttlMillis > 0 ? System.currentTimeMillis() + ttlMillis : 0L;
        entries.put(key, new Entry(key, dataSet.immutableView(), expiresAt));
        evictIfNeeded();
    }

    @Override
    public synchronized void invalidate(String key) {
        entries.remove(key);
    }

    @Override
    public synchronized void invalidateByDataSource(String dataSourceId) {
        String target = JQuickBIQueryCacheKey.hashOf(dataSourceId);
        removeIf(entry -> target.equals(extract(entry.key, "d=")));
    }

    @Override
    public synchronized void invalidateByTenant(String tenantId) {
        String target = JQuickBIQueryCacheKey.hashOf(tenantId);
        removeIf(entry -> target.equals(extract(entry.key, "t=")));
    }

    public synchronized void invalidateByDataSet(String dataSetDefinitionId) {
        String target = JQuickBIQueryCacheKey.hashOf(dataSetDefinitionId);
        removeIf(entry -> target.equals(extract(entry.key, "s=")));
    }

    @Override
    public synchronized void clear() {
        entries.clear();
    }

    public synchronized int size() {
        return entries.size();
    }

    private void evictIfNeeded() {
        while (entries.size() > capacity) {
            Iterator<Map.Entry<String, Entry>> iterator = entries.entrySet().iterator();
            if (!iterator.hasNext()) {
                return;
            }
            iterator.next();
            iterator.remove();
        }
    }

    private void removeIf(java.util.function.Predicate<Entry> predicate) {
        List<String> removals = new ArrayList<String>();
        for (Map.Entry<String, Entry> item : entries.entrySet()) {
            if (predicate.test(item.getValue())) {
                removals.add(item.getKey());
            }
        }
        for (String key : removals) {
            entries.remove(key);
        }
    }

    private static String extract(String key, String prefix) {
        int index = key.indexOf(prefix);
        if (index < 0) {
            return "";
        }
        int start = index + prefix.length();
        int end = key.indexOf('|', start);
        return end < 0 ? key.substring(start) : key.substring(start, end);
    }

    private static final class Entry {

        private final String key;

        private final JQuickBIDataSet dataSet;

        private final long expiresAt;

        private Entry(String key, JQuickBIDataSet dataSet, long expiresAt) {
            this.key = key;
            this.dataSet = dataSet;
            this.expiresAt = expiresAt;
        }
    }
}
