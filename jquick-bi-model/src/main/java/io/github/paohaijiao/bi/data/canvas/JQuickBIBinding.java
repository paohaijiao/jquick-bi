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
package io.github.paohaijiao.bi.data.canvas;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 元素数据绑定配置。仅描述引用关系，不执行查询。
 */
@Data
public class JQuickBIBinding implements JQuickBinding {

    private String dataSetDefinitionId;

    private String field;

    private String parameterName;

    private JQuickExpression expression;

    private Map<String, Object> options = new LinkedHashMap<String, Object>();

    public JQuickBIBinding() {
    }

    public JQuickBIBinding(String dataSetDefinitionId, String field) {
        this.dataSetDefinitionId = dataSetDefinitionId;
        this.field = field;
    }

    public JQuickBIBinding(String dataSetDefinitionId, String field, String parameterName, JQuickExpression expression, Map<String, Object> options) {
        this.dataSetDefinitionId = dataSetDefinitionId;
        this.field = field;
        this.parameterName = parameterName;
        this.expression = expression;
        if (options != null) {
            this.options = new LinkedHashMap<String, Object>(options);
        }
    }

    @Override
    public String getDataSetDefinitionId() {
        return dataSetDefinitionId;
    }

    @Override
    public String getField() {
        return field;
    }

    @Override
    public String getParameterName() {
        return parameterName;
    }

    @Override
    public JQuickExpression getExpression() {
        return expression;
    }

    @Override
    public Map<String, Object> getOptions() {
        return Collections.unmodifiableMap(options);
    }

    public void setOptions(Map<String, Object> options) {
        this.options = options == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(options);
    }
}
