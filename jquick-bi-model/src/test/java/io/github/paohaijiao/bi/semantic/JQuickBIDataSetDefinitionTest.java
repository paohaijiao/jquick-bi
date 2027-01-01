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
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.core.semantic.JQuickTimeGranularity;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.model.JQuickBICalculation;
import io.github.paohaijiao.bi.semantic.model.JQuickBIDimension;
import io.github.paohaijiao.bi.semantic.model.JQuickBIHierarchy;
import io.github.paohaijiao.bi.semantic.model.JQuickBIMetric;
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 数据集定义增删改与语义校验测试。
 */
class JQuickBIDataSetDefinitionTest {

    @Test
    void definitionCrudAndVersioningWork() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        long initialVersion = definition.getVersion();
        definition.addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        definition.addDimension(new JQuickBIDimension("province", "省份", JQuickDataType.STRING));
        definition.addDimension(new JQuickBIDimension("city", "城市", JQuickDataType.STRING));
        definition.addMetric(new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00"));
        definition.addCalculation(new JQuickBICalculation("tax", new JQuickBISemanticExpression("${amount} * 0.06"), Arrays.asList("amount")));
        definition.addHierarchy(new JQuickBIHierarchy("region-path", Arrays.asList("province", "city")));
        definition.addDefaultFilter(new JQuickQueryFilter("status", JQuickFilterOperator.EQ, "ACTIVE"));
        assertEquals(5, definition.getFields().size());
        assertEquals(3, definition.getDimensions().size());
        assertEquals(1, definition.getMetrics().size());
        assertEquals(1, definition.getCalculations().size());
        assertEquals(1, definition.getHierarchies().size());
        assertEquals(1, definition.getDefaultFilters().size());
        assertNotNull(definition.findDimension("region"));
        assertNotNull(definition.findMetric("amount"));
        assertNotNull(definition.findCalculation("tax"));
        assertEquals(true, definition.getVersion() > initialVersion);
        definition.checkVersion(definition.getVersion());
    }

    @Test
    void duplicateFieldIsRejected() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        assertEquals(JQuickErrorCode.SEMANTIC_CONFLICT, assertThrows(JQuickBIException.class,
                        () -> definition.addField(JQuickBITestSupport.field("region", JQuickDataType.STRING)))
                        .getErrorCode());
    }

    @Test
    void nameConflictBetweenDimensionAndMetricIsRejected() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        definition.addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        assertEquals(JQuickErrorCode.SEMANTIC_CONFLICT,
                assertThrows(JQuickBIException.class,
                        () -> definition.addMetric(new JQuickBIMetric("region", "地区值", JQuickAggregationType.SUM, 0, null, null)))
                        .getErrorCode());
    }

    @Test
    void missingDimensionFieldIsRejected() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING, assertThrows(JQuickBIException.class,
                        () -> definition.addDimension(new JQuickBIDimension(
                                "missing", "缺失", JQuickDataType.STRING))).getErrorCode());
    }

    @Test
    void invalidHierarchyIsRejected() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING,
                assertThrows(JQuickBIException.class,
                        () -> definition.addHierarchy(new JQuickBIHierarchy(
                                "bad-path", Arrays.asList("missing", "city")))).getErrorCode());
    }

    @Test
    void missingDefaultFilterFieldIsRejected() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING,
                assertThrows(JQuickBIException.class,
                        () -> definition.addDefaultFilter(new JQuickQueryFilter(
                                "missing", JQuickFilterOperator.EQ, "x"))).getErrorCode());
    }

    @Test
    void staleVersionIsRejected() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        long stale = definition.getVersion();
        definition.setDescription("更新描述");
        assertEquals(JQuickErrorCode.SEMANTIC_CONFLICT,
                assertThrows(JQuickBIException.class,
                        () -> definition.checkVersion(stale)).getErrorCode());
    }

    @Test
    void timeDimensionRequiresGranularity() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        JQuickBIDimension dimension = new JQuickBIDimension("region", "地区", JQuickDataType.STRING);
        dimension.setTimeDimension(true);
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> definition.addDimension(dimension)).getErrorCode());
    }

    @Test
    void timePathAutoFillsIntermediateLevels() {
        assertEquals(Arrays.asList("date.year", "date.quarter", "date.month", "date.week", "date.day"),
                JQuickBIHierarchy.timePath("date", JQuickTimeGranularity.YEAR, JQuickTimeGranularity.DAY));
    }
}
