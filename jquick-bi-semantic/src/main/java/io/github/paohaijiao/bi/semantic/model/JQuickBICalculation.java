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
import io.github.paohaijiao.bi.core.semantic.JQuickCalculation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 计算字段实现。
 */
public class JQuickBICalculation implements JQuickCalculation {

    private String name;

    private JQuickExpression expression;

    private List<String> dependencies = new ArrayList<String>();

    public JQuickBICalculation() {
    }

    public JQuickBICalculation(String name, JQuickExpression expression, List<String> dependencies) {
        setName(name);
        if (expression == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "计算表达式不能为 null");
        }
        this.expression = expression;
        setDependencies(dependencies);
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "计算字段名不能为空");
        }
        this.name = name;
    }

    @Override
    public JQuickExpression getExpression() {
        return expression;
    }

    public void setExpression(JQuickExpression expression) {
        if (expression == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "计算表达式不能为 null");
        }
        this.expression = expression;
    }

    @Override
    public List<String> getDependencies() {
        return Collections.unmodifiableList(dependencies);
    }

    public void setDependencies(List<String> dependencies) {
        this.dependencies = dependencies == null ? new ArrayList<String>() : new ArrayList<String>(dependencies);
    }
}
