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

package io.github.paohaijiao.bi.semantic.document;

import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.semantic.JQuickDimension;
import io.github.paohaijiao.bi.semantic.model.JQuickBIDimension;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DocumentPackageTest {

    /**
     * 校验维度文档与筛选文档与领域对象之间的往返转换。
     *
     * <pre>
     * 文档持久化的是定义本身，往返后生成等价查询
     * SELECT region AS "地区" FROM sales WHERE region = '华东' GROUP BY region;
     * </pre>
     */
    @Test
    void dimensionAndFilterDocumentsRoundTrip() {
        JQuickBIDimensionDocument document = JQuickBIDimensionDocument.fromDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        JQuickDimension dimension = document.toDimension();
        assertEquals("region", dimension.getName());
        assertEquals("地区", dimension.getLabel());
        assertEquals(JQuickDataType.STRING, dimension.getDataType());
        JQuickBIQueryFilterDocument filterDocument = JQuickBIQueryFilterDocument.fromFilter(new JQuickQueryFilter("region", JQuickFilterOperator.EQ, "华东"));
        JQuickQueryFilter filter = filterDocument.toFilter();
        assertEquals("region", filter.getField());
        assertEquals("华东", filter.getValue());
    }

    /**
     * 校验度量文档往返保真表达式与聚合方式。
     *
     * <pre>
     * 序列化还原后聚合与派生表达式不变
     * SELECT SUM(amount) * 0.06 AS "税额" FROM sales;
     * </pre>
     */
    @Test
    void metricDocumentRoundTripPreservesExpressionAndAggregation() {
        io.github.paohaijiao.bi.semantic.model.JQuickBIMetric metric = new io.github.paohaijiao.bi.semantic.model.JQuickBIMetric("tax", "税额", io.github.paohaijiao.bi.core.semantic.JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", new io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression("${amount} * 0.06"));
        JQuickBIMetricDocument document = JQuickBIMetricDocument.fromMetric(metric);
        assertEquals("${amount} * 0.06", document.getExpressionSource());
        io.github.paohaijiao.bi.semantic.model.JQuickBIMetric restored = document.toMetric();
        assertEquals("tax", restored.getName());
        assertEquals(io.github.paohaijiao.bi.core.semantic.JQuickAggregationType.SUM, restored.getAggregation());
        assertEquals("${amount} * 0.06", restored.getExpression().getSource());
    }
}
