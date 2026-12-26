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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 源文本表达式对象，仅保存表达式源文本，由 {@link JQuickExpressions} 校验后构造，供绑定与交互协议承载。
 *
 * <p>线程安全：构造后源文本不可变。</p>
 */
public final class JQuickSourceExpression implements JQuickExpression {

    private final String source;

    /**
     * 创建源文本表达式对象。
     *
     * @param source 表达式源文本，不能为空
     * @throws JQuickBIException 源文本为空时抛出 PARAM_REQUIRED
     */
    public JQuickSourceExpression(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        }
        this.source = source;
    }

    @Override
    public String getSource() {
        return source;
    }

    @Override
    public String toString() {
        return source;
    }
}
