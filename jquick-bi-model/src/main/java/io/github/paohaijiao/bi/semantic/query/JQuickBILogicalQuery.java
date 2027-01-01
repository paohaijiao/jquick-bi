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
package io.github.paohaijiao.bi.semantic.query;

import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQuerySort;
import lombok.Data;

import java.util.*;

/**
 * 与数据源无关的逻辑查询描述。交给 query 层转换为具体查询语法。
 */
@Data
public class JQuickBILogicalQuery {

    private String requestId;

    private String dataSetDefinitionId;

    private String dataSourceRef;

    private String sourceType;

    private List<JQuickBILogicalField> dimensions = new ArrayList<JQuickBILogicalField>();

    private List<JQuickBILogicalField> metrics = new ArrayList<JQuickBILogicalField>();

    private List<JQuickQueryFilter> filters = new ArrayList<JQuickQueryFilter>();

    private List<JQuickQuerySort> sorts = new ArrayList<JQuickQuerySort>();

    private int pageNo = 1;

    private int pageSize = 1000;

    private long timeoutMillis = 30000L;

    private Map<String, Object> variables = new LinkedHashMap<String, Object>();

    public List<JQuickBILogicalField> getDimensions() {
        return Collections.unmodifiableList(dimensions);
    }

    public void setDimensions(List<JQuickBILogicalField> dimensions) {
        this.dimensions = dimensions == null ? new ArrayList<JQuickBILogicalField>() : new ArrayList<JQuickBILogicalField>(dimensions);
    }

    public List<JQuickBILogicalField> getMetrics() {
        return Collections.unmodifiableList(metrics);
    }

    public void setMetrics(List<JQuickBILogicalField> metrics) {
        this.metrics = metrics == null ? new ArrayList<JQuickBILogicalField>() : new ArrayList<JQuickBILogicalField>(metrics);
    }

    public List<JQuickQueryFilter> getFilters() {
        return Collections.unmodifiableList(filters);
    }

    public void setFilters(List<JQuickQueryFilter> filters) {
        this.filters = filters == null ? new ArrayList<JQuickQueryFilter>() : new ArrayList<JQuickQueryFilter>(filters);
    }

    public List<JQuickQuerySort> getSorts() {
        return Collections.unmodifiableList(sorts);
    }

    public void setSorts(List<JQuickQuerySort> sorts) {
        this.sorts = sorts == null ? new ArrayList<JQuickQuerySort>() : new ArrayList<JQuickQuerySort>(sorts);
    }

    public Map<String, Object> getVariables() {
        return Collections.unmodifiableMap(variables);
    }

    public void setVariables(Map<String, Object> variables) {
        this.variables = variables == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(variables);
    }
}
