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

/**
 * 表达式源文本校验与构造入口。
 *
 * <p>解析语法复用 jquick-java 组件的 ANTLR 语法器，由核心表达式引擎统一维护，
 * 供绑定、语义与交互协议直接构造表达式对象，无需上层模块重复实现解析 SPI。</p>
 */
public final class JQuickExpressions {

    private JQuickExpressions() {
    }

    /**
     * 校验表达式源文本并构造表达式对象。
     *
     * @param source 表达式源文本，不能为空且语法需完整
     * @return 源文本表达式对象
     */
    public static JQuickExpression parse(String source) {
        JQuickExpressionEvaluator.validateSyntax(JQuickExpressionEvaluator.toScript(source));
        return new JQuickSourceExpression(source);
    }

    /**
     * 仅校验表达式源文本语法，不构造表达式对象。
     *
     * @param source 表达式源文本
     */
    public static void validate(String source) {
        JQuickExpressionEvaluator.validateSyntax(JQuickExpressionEvaluator.toScript(source));
    }
}
