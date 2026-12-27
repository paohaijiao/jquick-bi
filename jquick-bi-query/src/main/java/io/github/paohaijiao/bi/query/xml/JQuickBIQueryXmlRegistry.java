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
package io.github.paohaijiao.bi.query.xml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * XML 查询定义注册中心。按版本比对后热重载，旧版本不会覆盖新版本。
 */
public class JQuickBIQueryXmlRegistry {

    private final ConcurrentMap<String, JQuickBIQueryDefinition> definitions = new ConcurrentHashMap<String, JQuickBIQueryDefinition>();

    public int reload(InputStream input) {
        Map<String, JQuickBIQueryDefinition> loaded = JQuickBIQueryXmlLoader.load(input);
        int applied = 0;
        for (Map.Entry<String, JQuickBIQueryDefinition> entry : loaded.entrySet()) {
            JQuickBIQueryDefinition current = definitions.get(entry.getKey());
            if (current == null || entry.getValue().getVersion() >= current.getVersion()) {
                definitions.put(entry.getKey(), entry.getValue());
                applied++;
            }
        }
        return applied;
    }

    public JQuickBIQueryDefinition get(String id) {
        return definitions.get(id);
    }

    public void remove(String id) {
        definitions.remove(id);
    }

    public List<JQuickBIQueryDefinition> all() {
        return Collections.unmodifiableList(new ArrayList<JQuickBIQueryDefinition>(definitions.values()));
    }
}
