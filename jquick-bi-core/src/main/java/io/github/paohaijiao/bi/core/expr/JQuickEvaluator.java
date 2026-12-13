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
package io.github.paohaijiao.bi.core.expr;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;

import java.util.Map;

/**
 * 表达式求值 SPI。实现由自研表达式引擎提供，不绑定任何具体语法框架。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickEvaluator {

    /**
     * 在给定变量与上下文下求值。
     *
     * @param expression 已解析表达式，不可为 null
     * @param variables  变量映射，不可为 null
     * @param context    BI 上下文，可为 null
     * @return 求值结果
     * @throws JQuickBIException 表达式未解析、变量缺失或求值失败
     */
    Object evaluate(JQuickExpression expression, Map<String, Object> variables, JQuickBIContext context);

    /**
     * 在无 BI 上下文时求值。
     *
     * @param expression 已解析表达式
     * @param variables  变量映射
     * @return 求值结果
     * @throws JQuickBIException 表达式未解析或求值失败
     */
    default Object evaluate(JQuickExpression expression, Map<String, Object> variables) {
        return evaluate(expression, variables, null);
    }
}
