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
package io.github.paohaijiao.bi.query.adapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 数据源连通性探测与元数据探查结果。
 */
@Data
public class JQuickBIDataSourceMetadata {

    private final String dataSourceId;

    private final String connectorType;

    private final boolean reachable;

    private final String description;

    private final List<String> tables = new ArrayList<String>();

    private final Map<String, List<String>> columns = new LinkedHashMap<String, List<String>>();

    public JQuickBIDataSourceMetadata(String dataSourceId, String connectorType, boolean reachable, String description) {
        this.dataSourceId = dataSourceId;
        this.connectorType = connectorType;
        this.reachable = reachable;
        this.description = description;
    }

    public List<String> getTables() {
        return Collections.unmodifiableList(tables);
    }

    public void addTable(String table, List<String> tableColumns) {
        tables.add(table);
        columns.put(table, new ArrayList<String>(tableColumns));
    }

    public List<String> getColumns(String table) {
        List<String> values = columns.get(table);
        return values == null ? Collections.<String>emptyList(): Collections.unmodifiableList(values);
    }
}
