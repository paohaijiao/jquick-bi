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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.Data;

/**
 * XML 声明式查询定义。
 */
@Data
public class JQuickBIQueryDefinition {

    private final String id;

    private final String dataSourceId;

    private final String sql;

    private final long version;

    private final Set<String> variables = new LinkedHashSet<String>();

    public JQuickBIQueryDefinition(String id, String dataSourceId, String sql, long version, List<String> variables) {
        this.id = id;
        this.dataSourceId = dataSourceId;
        this.sql = sql;
        this.version = version;
        if (variables != null) {
            this.variables.addAll(variables);
        }
    }

    public List<String> getVariables() {
        return Collections.unmodifiableList(new ArrayList<String>(variables));
    }
}
