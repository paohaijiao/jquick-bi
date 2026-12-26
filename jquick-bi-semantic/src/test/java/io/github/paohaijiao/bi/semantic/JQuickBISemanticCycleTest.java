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
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.document.JQuickBICalculationDocument;
import io.github.paohaijiao.bi.semantic.document.JQuickBIDataSetDefinitionDocument;
import io.github.paohaijiao.bi.semantic.document.JQuickBIMetricDocument;
import io.github.paohaijiao.bi.semantic.model.JQuickBIMetric;
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 派生指标与计算字段循环依赖测试。
 */
class JQuickBISemanticCycleTest {

    @Test
    void derivedMetricCycleIsRejected() {
        JQuickBIDataSetDefinitionDocument document = JQuickBIDataSetDefinitionDocument.fromDefinition(JQuickBITestSupport.definition());
        document.getMetrics().add(metricDocument("m1", "${m2}"));
        document.getMetrics().add(metricDocument("m2", "${m1}"));
        assertEquals(JQuickErrorCode.SEMANTIC_CYCLE, assertThrows(JQuickBIException.class, document::toDefinition).getErrorCode());
    }

    @Test
    void derivedMetricCanReferenceExistingMetric() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        definition.addMetric(new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00"));
        definition.addMetric(new JQuickBIMetric("total", "总额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", new JQuickBISemanticExpression("${amount} * 2")));
        assertNotNull(definition.findMetric("total"));
    }

    @Test
    void calculationCycleIsRejected() {
        JQuickBIDataSetDefinitionDocument document = JQuickBIDataSetDefinitionDocument.fromDefinition(JQuickBITestSupport.definition());
        document.getCalculations().add(calculationDocument("c1", "${c2}", Arrays.asList("c2")));
        document.getCalculations().add(calculationDocument("c2", "${c1}", Arrays.asList("c1")));
        assertEquals(JQuickErrorCode.SEMANTIC_CYCLE, assertThrows(JQuickBIException.class, document::toDefinition).getErrorCode());
    }

    private static JQuickBIMetricDocument metricDocument(String name, String expressionSource) {
        JQuickBIMetricDocument document = new JQuickBIMetricDocument();
        document.setName(name);
        document.setLabel(name);
        document.setAggregation(JQuickAggregationType.SUM);
        document.setPrecision(0);
        document.setExpressionSource(expressionSource);
        return document;
    }

    private static JQuickBICalculationDocument calculationDocument(String name, String expressionSource, List<String> dependencies) {
        JQuickBICalculationDocument document = new JQuickBICalculationDocument();
        document.setName(name);
        document.setExpressionSource(expressionSource);
        document.setDependencies(dependencies);
        return document;
    }
}
