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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.query.JQuickQuerySort;
import io.github.paohaijiao.bi.core.semantic.JQuickCalculation;
import io.github.paohaijiao.bi.core.semantic.JQuickDataSetDefinition;
import io.github.paohaijiao.bi.core.semantic.JQuickDimension;
import io.github.paohaijiao.bi.core.semantic.JQuickMetric;
import io.github.paohaijiao.bi.semantic.validation.JQuickBISemanticValidator;

import java.util.*;

/**
 * 语义字段到逻辑查询描述的转换。不生成具体数据源查询语法。
 */
public final class JQuickBILogicalQueryConverter {

    private JQuickBILogicalQueryConverter() {
    }

    /**
     * 转换查询请求。
     * @return 逻辑查询描述
     */
    public static JQuickBILogicalQuery convert(JQuickDataSetDefinition definition, JQuickQueryRequest request) {
        JQuickBISemanticValidator.validate(definition);
        if (request == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询请求不能为 null");
        }
        if (!definition.getId().equals(request.getDataSetDefinitionId())) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "查询请求的数据集定义不匹配: " + request.getDataSetDefinitionId());
        }
        Set<String> fieldNames = new HashSet<String>();
        for (JQuickFieldMeta field : definition.getFields()) {
            fieldNames.add(field.getName());
        }
        Map<String, JQuickDimension> dimensionMap = new HashMap<String, JQuickDimension>();
        for (JQuickDimension dimension : definition.getDimensions()) {
            dimensionMap.put(dimension.getName(), dimension);
        }
        Map<String, JQuickMetric> metricMap = new HashMap<String, JQuickMetric>();
        for (JQuickMetric metric : definition.getMetrics()) {
            metricMap.put(metric.getName(), metric);
        }
        Set<String> semanticNames = new HashSet<String>();
        semanticNames.addAll(fieldNames);
        semanticNames.addAll(dimensionMap.keySet());
        semanticNames.addAll(metricMap.keySet());
        for (JQuickCalculation calculation : definition.getCalculations()) {
            semanticNames.add(calculation.getName());
        }
        JQuickBILogicalQuery query = new JQuickBILogicalQuery();
        query.setRequestId(request.getId());
        query.setDataSetDefinitionId(definition.getId());
        query.setDataSourceRef(definition.getDataSourceRef());
        query.setSourceType(definition.getSourceType());
        query.setPageNo(request.getPageNo());
        query.setPageSize(request.getPageSize());
        query.setTimeoutMillis(request.getTimeoutMillis());
        query.setVariables(request.getVariables());
        List<JQuickBILogicalField> dimensions = new ArrayList<JQuickBILogicalField>();
        for (String name : request.getDimensions()) {
            JQuickDimension dimension = dimensionMap.get(name);
            if (dimension == null) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "语义维度不存在: " + name);
            }
            dimensions.add(new JQuickBILogicalField(dimension.getName(), dimension.getLabel(), dimension.getDataType(), null, null));
        }
        query.setDimensions(dimensions);
        List<JQuickBILogicalField> metrics = new ArrayList<JQuickBILogicalField>();
        for (String name : request.getMetrics()) {
            JQuickMetric metric = metricMap.get(name);
            if (metric == null) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "语义度量不存在: " + name);
            }
            JQuickExpression expression = metric.getExpression();
            metrics.add(new JQuickBILogicalField(metric.getName(), metric.getLabel(), null, metric.getAggregation(), expression == null ? null : expression.getSource()));
        }
        query.setMetrics(metrics);
        List<JQuickQueryFilter> filters = new ArrayList<JQuickQueryFilter>();
        for (JQuickQueryFilter filter : definition.getDefaultFilters()) {
            validateFilterField(filter.getField(), semanticNames);
            filters.add(copyFilter(filter));
        }
        for (JQuickQueryFilter filter : request.getFilters()) {
            validateFilterField(filter.getField(), semanticNames);
            filters.add(copyFilter(filter));
        }
        query.setFilters(filters);
        List<JQuickQuerySort> sorts = new ArrayList<JQuickQuerySort>();
        for (JQuickQuerySort sort : request.getSorts()) {
            if (!semanticNames.contains(sort.getField())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "排序字段不存在: " + sort.getField());
            }
            sorts.add(new JQuickQuerySort(sort.getField(), sort.isAscending()));
        }
        query.setSorts(sorts);
        return query;
    }

    private static void validateFilterField(String field, Set<String> semanticNames) {
        if (!semanticNames.contains(field)) {
            throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "筛选字段不存在: " + field);
        }
    }

    private static JQuickQueryFilter copyFilter(JQuickQueryFilter filter) {
        return new JQuickQueryFilter(filter.getField(), filter.getOperator(), filter.getValue());
    }
}
