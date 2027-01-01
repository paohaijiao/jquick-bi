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
package io.github.paohaijiao.bi.semantic;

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
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;
import io.github.paohaijiao.bi.semantic.query.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.semantic.query.JQuickBILogicalQueryConverter;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 语义字段到逻辑查询描述的转换测试。
 */
class JQuickBILogicalQueryTest {

    @Test
    void convertsSemanticFieldsAndMergesDefaultFilters() {
        JQuickBIDataSetDefinition definition = definitionWithMetrics();
        definition.addDefaultFilter(new JQuickQueryFilter("status", JQuickFilterOperator.EQ, "ACTIVE"));
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .id("query-1")
                .dataSetDefinitionId(definition.getId())
                .dimension("region")
                .metric("amount")
                .filter(new JQuickQueryFilter("amount", JQuickFilterOperator.GE, 100))
                .sort(new JQuickQuerySort("region", true))
                .page(2, 50)
                .build();
        request.setVariables(Collections.<String, Object>singletonMap("tenant", "t1"));

        JQuickBILogicalQuery query = JQuickBILogicalQueryConverter.convert(definition, request);

        assertEquals("ds-1", query.getDataSourceRef());
        assertEquals("table", query.getSourceType());
        assertEquals(1, query.getDimensions().size());
        assertEquals("地区", query.getDimensions().get(0).getLabel());
        assertEquals(JQuickAggregationType.SUM, query.getMetrics().get(0).getAggregation());
        assertEquals(2, query.getFilters().size());
        assertEquals("status", query.getFilters().get(0).getField());
        assertEquals("amount", query.getFilters().get(1).getField());
        assertEquals(1, query.getSorts().size());
        assertEquals(2, query.getPageNo());
        assertEquals(50, query.getPageSize());
        assertEquals("t1", query.getVariables().get("tenant"));
    }

    @Test
    void missingSemanticDimensionIsRejected() {
        JQuickBIDataSetDefinition definition = definitionWithMetrics();
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .dataSetDefinitionId(definition.getId())
                .dimension("missing")
                .build();

        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBILogicalQueryConverter.convert(definition, request)).getErrorCode());
    }

    @Test
    void mismatchedDefinitionIsRejected() {
        JQuickBIDataSetDefinition definition = definitionWithMetrics();
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .dataSetDefinitionId("other-definition")
                .build();

        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBILogicalQueryConverter.convert(definition, request)).getErrorCode());
    }

    @Test
    void derivedMetricExpressionCarriedIntoLogicalQuery() {
        JQuickBIDataSetDefinition definition = definitionWithMetrics();
        definition.addMetric(new JQuickBIMetric("total", "总额", JQuickAggregationType.SUM,
                2, "CNY", "#,##0.00", new JQuickBISemanticExpression("${amount} * 2")));
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .dataSetDefinitionId(definition.getId())
                .metric("total")
                .build();

        JQuickBILogicalQuery query = JQuickBILogicalQueryConverter.convert(definition, request);
        assertEquals("${amount} * 2", query.getMetrics().get(0).getExpressionSource());
    }

    private static JQuickBIDataSetDefinition definitionWithMetrics() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        definition.addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        definition.addMetric(new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00"));
        return definition;
    }
}
