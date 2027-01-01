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
package io.github.paohaijiao.bi.semantic.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.core.semantic.JQuickMetric;
import lombok.Data;

/**
 * 语义度量实现。
 */
@Data
public class JQuickBIMetric implements JQuickMetric {

    private String name;

    private String label;

    private JQuickAggregationType aggregation;

    private int precision;

    private String unit;

    private String format;

    private JQuickExpression expression;

    public JQuickBIMetric() {
    }

    public JQuickBIMetric(String name, String label, JQuickAggregationType aggregation, int precision, String unit, String format) {
        this(name, label, aggregation, precision, unit, format, null);
    }

    public JQuickBIMetric(String name, String label, JQuickAggregationType aggregation, int precision, String unit, String format, JQuickExpression expression) {
        setName(name);
        this.label = label;
        if (aggregation == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "度量聚合方式不能为 null");
        }
        this.aggregation = aggregation;
        if (precision < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数值精度不能为负数: " + precision);
        }
        this.precision = precision;
        this.unit = unit;
        this.format = format;
        this.expression = expression;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "度量字段名不能为空");
        }
        this.name = name;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public JQuickAggregationType getAggregation() {
        return aggregation;
    }

    public void setAggregation(JQuickAggregationType aggregation) {
        if (aggregation == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "度量聚合方式不能为 null");
        }
        this.aggregation = aggregation;
    }

    @Override
    public int getPrecision() {
        return precision;
    }

    public void setPrecision(int precision) {
        if (precision < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数值精度不能为负数: " + precision);
        }
        this.precision = precision;
    }

    @Override
    public String getUnit() {
        return unit;
    }

    @Override
    public String getFormat() {
        return format;
    }

    @Override
    public JQuickExpression getExpression() {
        return expression;
    }

    public boolean isDerived() {
        return expression != null && expression.getSource() != null && !expression.getSource().trim().isEmpty();
    }
}
