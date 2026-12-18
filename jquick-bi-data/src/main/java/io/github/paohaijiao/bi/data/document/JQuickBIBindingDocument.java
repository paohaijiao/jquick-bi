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
package io.github.paohaijiao.bi.data.document;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 数据绑定的持久化表示。
 */
@Data
public class JQuickBIBindingDocument {

    private String dataSetDefinitionId;

    private String field;

    private String parameterName;

    private String expressionSource;

    private Map<String, Object> options = new LinkedHashMap<String, Object>();

    public JQuickBIBindingDocument() {
    }

    public static JQuickBIBindingDocument fromBinding(JQuickBinding binding) {
        if (binding == null) {
            return null;
        }
        JQuickBIBindingDocument document = new JQuickBIBindingDocument();
        document.dataSetDefinitionId = binding.getDataSetDefinitionId();
        document.field = binding.getField();
        document.parameterName = binding.getParameterName();
        JQuickExpression expression = binding.getExpression();
        document.expressionSource = expression == null ? null : expression.getSource();
        document.options = new LinkedHashMap<String, Object>(binding.getOptions());
        return document;
    }

    public JQuickBIBinding toBinding() {
        JQuickExpression expression = expressionSource == null || expressionSource.isEmpty() ? null : new JQuickBIExpression(expressionSource);
        return new JQuickBIBinding(dataSetDefinitionId, field, parameterName, expression, options);
    }

    public void setOptions(Map<String, Object> options) {
        this.options = options == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(options);
    }
}
