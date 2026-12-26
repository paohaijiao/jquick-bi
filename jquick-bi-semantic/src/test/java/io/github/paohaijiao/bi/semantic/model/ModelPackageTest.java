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

package io.github.paohaijiao.bi.semantic.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.core.semantic.JQuickTimeGranularity;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelPackageTest {

    /**
     * 校验维度字段名与数据类型必填，且枚举值映射做防御性拷贝。
     *
     * <pre>
     *  维度即 GROUP BY 列；枚举值映射提供 code → 显示名
     * SELECT region, CASE region WHEN 'EC' THEN '华东' END AS "地区"
     * FROM sales GROUP BY region;
     * </pre>
     */
    @Test
    void dimensionValidatesNameAndDataTypeAndCopiesEnumValues() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickBIDimension(" ", "地区", JQuickDataType.STRING)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickBIDimension("region", "地区", null)).getErrorCode());
        Map<String, String> source = new LinkedHashMap<String, String>();
        source.put("EC", "华东");
        JQuickBIDimension dimension = new JQuickBIDimension("region", "地区", JQuickDataType.STRING, false, null, source, null);
        source.put("NC", "华北");
        assertEquals(1, dimension.getEnumValues().size());
        assertEquals("华东", dimension.getEnumValues().get("EC"));
        assertThrows(UnsupportedOperationException.class, () -> dimension.getEnumValues().put("X", "x"));
        assertFalse(dimension.isTimeDimension());
        JQuickBIDimension timeDimension = new JQuickBIDimension("order_date", "订单日期", JQuickDataType.DATE, true, "yyyy-MM-dd", null, JQuickTimeGranularity.DAY);
        assertTrue(timeDimension.isTimeDimension());
        assertEquals(JQuickTimeGranularity.DAY, timeDimension.getTimeGranularity());
        assertEquals("yyyy-MM-dd", timeDimension.getFormat());
    }

    /**
     * 校验度量聚合方式与精度校验，以及派生标识判定。
     *
     * <pre>
     *  基础度量 ROUND(SUM(amount), 2)；派生度量基于表达式
     * SELECT ROUND(SUM(amount), 2) AS "金额",
     *        ROUND(SUM(amount) * 0.06, 2) AS "税额"
     * FROM sales;
     * </pre>
     */
    @Test
    void metricValidatesAggregationAndPrecisionAndDerivedFlag() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickBIMetric("amount", "金额", null, 2, "CNY", null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID, assertThrows(JQuickBIException.class, () -> new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, -1, "CNY", null)).getErrorCode());
        JQuickBIMetric base = new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00");
        assertFalse(base.isDerived());
        assertEquals(JQuickAggregationType.SUM, base.getAggregation());
        assertEquals(2, base.getPrecision());
        JQuickBIMetric derived = new JQuickBIMetric("tax", "税额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", new JQuickBISemanticExpression("${amount} * 0.06"));
        assertTrue(derived.isDerived());
        assertEquals("${amount} * 0.06", derived.getExpression().getSource());
    }

    /**
     * 校验计算字段依赖清单只读且拒绝 null 表达式。
     *
     * <pre>
     *  计算字段依赖 amount，表达式不可为空
     * SELECT amount * 0.06 AS tax FROM sales;  -- 依赖列 amount 必须先存在
     * </pre>
     */
    @Test
    void calculationKeepsDependenciesReadOnlyAndRejectsNullExpression() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickBICalculation("tax", null, Arrays.asList("amount"))).getErrorCode());
        JQuickBICalculation calculation = new JQuickBICalculation("tax", new JQuickBISemanticExpression("${amount} * 0.06"), Arrays.asList("amount"));
        assertEquals("tax", calculation.getName());
        assertEquals(Collections.singletonList("amount"), calculation.getDependencies());
        assertThrows(UnsupportedOperationException.class, () -> calculation.getDependencies().add("other"));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> calculation.setExpression(null)).getErrorCode());
    }

    /**
     * 校验层级至少包含两个维度，并验证时间下钻路径自动生成。
     *
     * <pre>
     * 层级下钻：从年到日自动补齐中间粒度
     * SELECT YEAR(date), QUARTER(date), MONTH(date), WEEK(date), DAY(date), SUM(amount)
     * FROM sales
     * GROUP BY YEAR(date), QUARTER(date), MONTH(date), WEEK(date), DAY(date);
     * </pre>
     */
    @Test
    void hierarchyRequiresAtLeastTwoLevelsAndGeneratesTimePath() {
        assertEquals(JQuickErrorCode.PARAM_INVALID, assertThrows(JQuickBIException.class, () -> new JQuickBIHierarchy("geo", Collections.singletonList("province"))).getErrorCode());
        JQuickBIHierarchy hierarchy = new JQuickBIHierarchy("geo", Arrays.asList("province", "city"));
        assertEquals(Arrays.asList("province", "city"), hierarchy.getDimensionNames());
        assertThrows(UnsupportedOperationException.class, () -> hierarchy.getDimensionNames().add("region"));
        assertEquals(Arrays.asList("date.year", "date.quarter", "date.month", "date.week", "date.day"), JQuickBIHierarchy.timePath("date", JQuickTimeGranularity.YEAR, JQuickTimeGranularity.DAY));
        assertEquals(JQuickErrorCode.PARAM_INVALID, assertThrows(JQuickBIException.class, () -> JQuickBIHierarchy.timePath("date", JQuickTimeGranularity.DAY, JQuickTimeGranularity.YEAR)).getErrorCode());
    }

    /**
     * 校验语义表达式拒绝空白源文本并提取去重后的引用名称。
     *
     * <pre>
     * 表达式 ${amount} * 0.06 + ${tax.rate} 引用列 amount、tax.rate
     * SELECT amount * 0.06 + tax_rate AS tax FROM sales;
     * </pre>
     */
    @Test
    void semanticExpressionRejectsBlankSourceAndExtractsDistinctReferences() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickBISemanticExpression("  ")).getErrorCode());
        JQuickBISemanticExpression expression = new JQuickBISemanticExpression("${amount} * 0.06 + ${amount} + ${tax.rate}");
        assertEquals(Arrays.asList("amount", "tax.rate"), expression.getReferences());
        assertEquals("${amount} * 0.06 + ${amount} + ${tax.rate}", expression.toString());
    }
}
