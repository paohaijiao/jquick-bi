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
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.document.JQuickBIDataSetDefinitionDocument;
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
 * 语义定义文档与快照测试。
 */
class JQuickBIDataSetDefinitionDocumentTest {

    @Test
    void documentJsonRoundTripPreservesModel() {
        JQuickBIDataSetDefinition definition = fullDefinition();
        JQuickBIDataSetDefinitionDocument document = definition.toDocument();
        String json = JQuickJsonUtils.toJson(document);
        JQuickBIDataSetDefinitionDocument restoredDocument = JQuickJsonUtils.fromJson(json, JQuickBIDataSetDefinitionDocument.class);
        JQuickBIDataSetDefinition restored = restoredDocument.toDefinition();
        assertEquals("ds-def-1", restored.getId());
        assertEquals(5, restored.getFields().size());
        assertEquals(3, restored.getDimensions().size());
        assertEquals(2, restored.getMetrics().size());
        assertEquals(1, restored.getCalculations().size());
        assertEquals(1, restored.getHierarchies().size());
        assertEquals(1, restored.getDefaultFilters().size());
        assertNotNull(restored.findMetric("total"));
        assertEquals("${amount} * 2", restored.findMetric("total").getExpression().getSource());
        assertEquals("ACTIVE", restored.getDefaultFilters().get(0).getValue());
    }

    @Test
    void snapshotReproducesHistoricalDefinition() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        long snapshotVersion = definition.getVersion();
        definition.addField(JQuickBITestSupport.field("extra", JQuickDataType.STRING));
        JQuickBIDataSetDefinition historical = definition.definitionAt(snapshotVersion);
        assertEquals(snapshotVersion, historical.getVersion());
        assertEquals(5, historical.getFields().size());
        assertEquals(6, definition.getFields().size());
    }

    @Test
    void nullDocumentIsRejected() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickBIDataSetDefinition.fromDocument(null)).getErrorCode());
    }

    private static JQuickBIDataSetDefinition fullDefinition() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        definition.addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        definition.addDimension(new JQuickBIDimension("province", "省份", JQuickDataType.STRING));
        definition.addDimension(new JQuickBIDimension("city", "城市", JQuickDataType.STRING));
        definition.addMetric(new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00"));
        definition.addMetric(new JQuickBIMetric("total", "总额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", new JQuickBISemanticExpression("${amount} * 2")));
        definition.addCalculation(new JQuickBICalculation("tax",
          new JQuickBISemanticExpression("${amount} * 0.06"), Arrays.asList("amount")));
        definition.addHierarchy(new JQuickBIHierarchy("region-path", Arrays.asList("province", "city")));
        definition.addDefaultFilter(new JQuickQueryFilter("status", JQuickFilterOperator.EQ, "ACTIVE"));
        return definition;
    }
}
