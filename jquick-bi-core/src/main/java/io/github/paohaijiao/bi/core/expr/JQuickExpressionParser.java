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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;

/**
 * 表达式解析 SPI。解析实现由自研表达式引擎提供并注册。
 *
 * <p>线程安全：实现需无状态或线程安全，供并发调用。</p>
 */
public interface JQuickExpressionParser {

    /**
     * 判断该解析器是否接受给定表达式。
     *
     * @param source 表达式源文本
     * @return 接受返回 true
     */
    default boolean supports(String source) {
        return source != null;
    }

    /**
     * 解析表达式源文本。
     *
     * @param source 表达式源文本，不可为空
     * @return 表达式对象
     * @throws JQuickBIException 表达式为空或语法非法
     */
    JQuickExpression parse(String source);
}
