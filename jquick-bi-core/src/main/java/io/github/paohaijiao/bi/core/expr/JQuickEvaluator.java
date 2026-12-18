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
package io.github.paohaijiao.bi.core.expr;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;

import java.util.Map;

/**
 * 表达式求值 SPI。直接接受表达式源文本，解析与求值由表达式引擎完成。
 */
public interface JQuickEvaluator {

    /**
     * 求值表达式源文本。
     *
     * @param source    表达式源文本
     * @param variables 变量表
     * @param context   业务上下文，可为 null
     * @return 求值结果
     */
    Object evaluate(String source, Map<String, Object> variables, JQuickBIContext context);

    /**
     * 求值表达式源文本，不传业务上下文。
     *
     * @param source    表达式源文本
     * @param variables 变量表
     * @return 求值结果
     */
    default Object evaluate(String source, Map<String, Object> variables) {
        return evaluate(source, variables, null);
    }

    /**
     * 求值表达式对象。
     *
     * @param expression 表达式对象
     * @param variables  变量表
     * @param context    业务上下文，可为 null
     * @return 求值结果
     */
    default Object evaluate(JQuickExpression expression, Map<String, Object> variables, JQuickBIContext context) {
        if (expression == null) {
            throw new IllegalArgumentException("表达式对象不能为 null");
        }
        return evaluate(expression.getSource(), variables, context);
    }

    /**
     * 求值表达式对象，不传业务上下文。
     *
     * @param expression 表达式对象
     * @param variables  变量表
     * @return 求值结果
     */
    default Object evaluate(JQuickExpression expression, Map<String, Object> variables) {
        return evaluate(expression, variables, null);
    }
}
