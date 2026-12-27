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
package io.github.paohaijiao.bi.query.plan;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.query.JQuickQuerySort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Data;
/**
 * 数据源无关的逻辑查询。字段映射由语义层提供，本模块只负责转换为连接器语法。
 */
@Data
public class JQuickBILogicalQuery {

    public static final String ATTRIBUTE_KEY = "bi.query.logicalPlan";

    private String requestId;

    private String dataSetDefinitionId;

    private String dataSourceId;

    private String connectorType;

    private final List<JQuickBILogicalField> fields = new ArrayList<JQuickBILogicalField>();

    private final List<JQuickQueryFilter> filters = new ArrayList<JQuickQueryFilter>();

    private final List<JQuickQuerySort> sorts = new ArrayList<JQuickQuerySort>();

    private final Map<String, Object> connectorProperties = new LinkedHashMap<String, Object>();

    private final Set<String> allowedVariables = new LinkedHashSet<String>();

    private final Map<String, Object> variables = new LinkedHashMap<String, Object>();

    private int pageNo = 1;

    private int pageSize = 1000;

    private long timeoutMillis = 30000L;

    public JQuickBILogicalQuery() {
    }

    public void setDataSourceId(String dataSourceId) {
        if (dataSourceId == null || dataSourceId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据源标识不能为空");
        }
        this.dataSourceId = dataSourceId;
    }

    public List<JQuickBILogicalField> getFields() {
        return Collections.unmodifiableList(fields);
    }

    public void addField(JQuickBILogicalField field) {
        if (field == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询字段不能为 null");
        }
        fields.add(field);
    }

    public List<JQuickQueryFilter> getFilters() {
        return Collections.unmodifiableList(filters);
    }

    public void addFilter(JQuickQueryFilter filter) {
        if (filter == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "筛选条件不能为 null");
        }
        filters.add(filter);
    }

    public List<JQuickQuerySort> getSorts() {
        return Collections.unmodifiableList(sorts);
    }

    public void addSort(JQuickQuerySort sort) {
        if (sort == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "排序条件不能为 null");
        }
        sorts.add(sort);
    }

    public Map<String, Object> getConnectorProperties() {
        return Collections.unmodifiableMap(connectorProperties);
    }

    public void addConnectorProperty(String name, Object value) {
        if (name == null || !name.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "连接器属性名不合法: " + name);
        }
        connectorProperties.put(name, value);
    }

    public Set<String> getAllowedVariables() {
        return Collections.unmodifiableSet(allowedVariables);
    }

    public void allowVariable(String name) {
        if (name == null || !name.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "变量名不合法: " + name);
        }
        allowedVariables.add(name);
    }

    public Map<String, Object> getVariables() {
        return Collections.unmodifiableMap(variables);
    }

    public void setVariable(String name, Object value) {
        allowVariable(name);
        variables.put(name, value);
    }

    public void setPageNo(int pageNo) {
        if (pageNo < 1) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "页码必须从 1 开始");
        }
        this.pageNo = pageNo;
    }

    public void setPageSize(int pageSize) {
        if (pageSize < 1) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "每页条数必须大于 0");
        }
        this.pageSize = pageSize;
    }

    public void setTimeoutMillis(long timeoutMillis) {
        if (timeoutMillis <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "查询超时预算必须大于 0");
        }
        this.timeoutMillis = timeoutMillis;
    }

    /**
     * 合并本次请求的筛选、排序、变量与分页参数，原计划保持不变。
     */
    public JQuickBILogicalQuery copyFor(JQuickQueryRequest request) {
        JQuickBILogicalQuery copy = new JQuickBILogicalQuery();
        copy.requestId = request.getId();
        copy.dataSetDefinitionId = dataSetDefinitionId;
        copy.dataSourceId = dataSourceId;
        copy.connectorType = connectorType;
        copy.pageNo = request.getPageNo();
        copy.pageSize = request.getPageSize();
        copy.timeoutMillis = request.getTimeoutMillis();
        copy.fields.addAll(fields);
        copy.filters.addAll(filters);
        copy.filters.addAll(request.getFilters());
        copy.sorts.addAll(sorts);
        copy.sorts.addAll(request.getSorts());
        copy.connectorProperties.putAll(connectorProperties);
        copy.allowedVariables.addAll(allowedVariables);
        copy.variables.putAll(variables);
        for (Map.Entry<String, Object> entry : request.getVariables().entrySet()) {
            copy.setVariable(entry.getKey(), entry.getValue());
        }
        return copy;
    }
}
