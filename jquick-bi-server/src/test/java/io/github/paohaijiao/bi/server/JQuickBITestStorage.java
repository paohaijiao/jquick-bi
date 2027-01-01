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
package io.github.paohaijiao.bi.server;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;

import java.util.*;

/**
 * 测试中经 SPI 注册的内存存储。
 */
@Priority(1)
public class JQuickBITestStorage implements JQuickStorage {

    public static final Map<String, Map<String, Object>> STORE =
            new LinkedHashMap<String, Map<String, Object>>();

    @Override
    public String getBackendType() {
        return "test";
    }

    @Override
    public void save(String namespace, String key, Map<String, Object> document) {
        STORE.put(namespace + ":" + key, new LinkedHashMap<String, Object>(document));
    }

    @Override
    public Map<String, Object> load(String namespace, String key) {
        return STORE.get(namespace + ":" + key);
    }

    @Override
    public void delete(String namespace, String key) {
        STORE.remove(namespace + ":" + key);
    }

    @Override
    public boolean exists(String namespace, String key) {
        return STORE.containsKey(namespace + ":" + key);
    }

    @Override
    public List<String> list(String namespace) {
        List<String> result = new ArrayList<String>();
        for (String key : STORE.keySet()) {
            if (key.startsWith(namespace + ":")) {
                result.add(key.substring(namespace.length() + 1));
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public String backup() {
        return String.valueOf(STORE.size());
    }

    @Override
    public void restore(String backup) {
        STORE.clear();
    }
}
