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

package io.github.paohaijiao.bi.semantic.query;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.query.JQuickQuerySort;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.model.JQuickBIDimension;
import io.github.paohaijiao.bi.semantic.model.JQuickBIMetric;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryPackageTest {

    /**
     * 校验逻辑字段承载维度或度量的元数据。
     *
     * <pre>
     *  维度字段对应 GROUP BY region；度量字段对应 SUM(amount)
     * SELECT region, SUM(amount) FROM sales GROUP BY region;
     * </pre>
     */
    @Test
    void logicalFieldCarriesDimensionOrMetricMetadata() {
        JQuickBILogicalField dimension = new JQuickBILogicalField("region", "地区", JQuickDataType.STRING, null, null);
        assertEquals("region", dimension.getName());
        assertEquals(JQuickDataType.STRING, dimension.getDataType());
        JQuickBILogicalField metric = new JQuickBILogicalField("amount", "金额", null, JQuickAggregationType.SUM, "${amount} * 2");
        assertEquals(JQuickAggregationType.SUM, metric.getAggregation());
        assertEquals("${amount} * 2", metric.getExpressionSource());
    }

    /**
     * 校验逻辑查询暴露不可变集合视图并提供默认分页参数。
     *
     * <pre>
     *  默认分页 LIMIT 1000 OFFSET 0；维度与变量集合对外只读
     * SELECT region FROM sales LIMIT 1000 OFFSET 0;
     * </pre>
     */
    @Test
    void logicalQueryExposesImmutableCollectionsAndDefaultPaging() {
        JQuickBILogicalQuery query = new JQuickBILogicalQuery();
        assertEquals(1, query.getPageNo());
        assertEquals(1000, query.getPageSize());
        assertEquals(30000L, query.getTimeoutMillis());

        List<JQuickBILogicalField> dims = new java.util.ArrayList<JQuickBILogicalField>();
        dims.add(new JQuickBILogicalField("region", "地区", JQuickDataType.STRING, null, null));
        query.setDimensions(dims);
        dims.clear();
        assertEquals(1, query.getDimensions().size());
        assertThrows(UnsupportedOperationException.class, () -> query.getDimensions().add(new JQuickBILogicalField()));

        Map<String, Object> vars = new LinkedHashMap<String, Object>();
        vars.put("rate", 0.06);
        query.setVariables(vars);
        vars.put("extra", 1);
        assertEquals(1, query.getVariables().size());
        assertThrows(UnsupportedOperationException.class, () -> query.getVariables().put("x", 2));
    }

    /**
     * 校验转换器拒绝定义不匹配与未知语义字段。
     *
     * <pre>
     * -- 引用未定义的数据集或列等价于对不存在的表/列发起查询，须拒绝
     * SELECT missing FROM other_table;  -- 无此语义维度，拒绝
     * </pre>
     */
    @Test
    void converterRejectsMismatchedDefinitionAndUnknownSemanticField() {
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition("ds-def-q", "销售", "ds-q", "table").addField(new io.github.paohaijiao.bi.core.model.JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true)).addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        JQuickQueryRequest mismatch = new JQuickQueryRequest();
        mismatch.setDataSetDefinitionId("other-def");
        assertEquals(JQuickErrorCode.PARAM_INVALID, assertThrows(JQuickBIException.class, () -> JQuickBILogicalQueryConverter.convert(definition, mismatch)).getErrorCode());
        JQuickQueryRequest unknownDim = new JQuickQueryRequest();
        unknownDim.setDataSetDefinitionId("ds-def-q");
        unknownDim.setDimensions(Arrays.asList("missing"));
        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING, assertThrows(JQuickBIException.class, () -> JQuickBILogicalQueryConverter.convert(definition, unknownDim)).getErrorCode());
    }

    /**
     * 校验转换器能装配包含维度、度量、筛选与排序的逻辑查询。
     *
     * <pre>
     * 语义转换产出与数据源无关的逻辑查询
     * SELECT region, SUM(amount) AS amount
     * FROM sales
     * WHERE region = '华东' AND amount &gt; 100   -- 默认筛选 + 请求筛选
     * GROUP BY region
     * ORDER BY amount DESC;                     -- 排序
     * </pre>
     */
    @Test
    void converterBuildsLogicalQueryWithDimensionsMetricsFiltersAndSorts() {
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition("ds-def-q2", "订单", "ds-q2", "table")
                .addField(new io.github.paohaijiao.bi.core.model.JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true))
                .addField(new io.github.paohaijiao.bi.core.model.JQuickFieldMeta("amount", "金额", JQuickDataType.DOUBLE, true))
                .addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING))
                .addMetric(new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00"))
                .addDefaultFilter(new JQuickQueryFilter("region", JQuickFilterOperator.EQ, "华东"));

        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .id("req-1")
                .dataSetDefinitionId("ds-def-q2")
                .dimension("region")
                .metric("amount")
                .filter(new JQuickQueryFilter("amount", JQuickFilterOperator.GT, 100))
                .sort(new JQuickQuerySort("amount", false))
                .build();

        JQuickBILogicalQuery logical = JQuickBILogicalQueryConverter.convert(definition, request);
        assertEquals("req-1", logical.getRequestId());
        assertEquals("ds-q2", logical.getDataSourceRef());
        assertEquals(1, logical.getDimensions().size());
        assertEquals("region", logical.getDimensions().get(0).getName());
        assertEquals(JQuickAggregationType.SUM, logical.getMetrics().get(0).getAggregation());
        assertEquals(2, logical.getFilters().size());
        assertEquals(1, logical.getSorts().size());
    }
}
