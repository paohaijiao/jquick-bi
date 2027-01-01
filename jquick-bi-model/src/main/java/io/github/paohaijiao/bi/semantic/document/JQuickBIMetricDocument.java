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
package io.github.paohaijiao.bi.semantic.document;

import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.core.semantic.JQuickMetric;
import io.github.paohaijiao.bi.semantic.model.JQuickBIMetric;
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;
import lombok.Data;

/**
 * 语义度量的持久化表示。
 */
@Data
public class JQuickBIMetricDocument {

    private String name;

    private String label;

    private JQuickAggregationType aggregation;

    private int precision;

    private String unit;

    private String format;

    private String expressionSource;

    public static JQuickBIMetricDocument fromMetric(JQuickMetric metric) {
        JQuickBIMetricDocument document = new JQuickBIMetricDocument();
        document.name = metric.getName();
        document.label = metric.getLabel();
        document.aggregation = metric.getAggregation();
        document.precision = metric.getPrecision();
        document.unit = metric.getUnit();
        document.format = metric.getFormat();
        JQuickExpression expression = metric.getExpression();
        document.expressionSource = expression == null ? null : expression.getSource();
        return document;
    }

    public JQuickBIMetric toMetric() {
        JQuickBISemanticExpression expression = expressionSource == null || expressionSource.isEmpty() ? null : new JQuickBISemanticExpression(expressionSource);
        return new JQuickBIMetric(name, label, aggregation, precision, unit, format, expression);
    }

}
