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
package io.github.paohaijiao.bi.core.expr.spi;

import com.github.paohaijiao.function.domain.JQuickBaseFunctionFunctionProvider;
import io.github.paohaijiao.bi.core.expr.JQuickExpressionFunctions;

/**
 * BI 内置函数提供者基类。
 *
 * <p>基于 jquick-transform-function 的 {@code JQuickMethodFunctionProvider} SPI 扩展点，
 * 由 jquick-java 的 {@code Builtin::NAME(...)} 语法直接调用。语义实现复用
 * {@link JQuickExpressionFunctions}，返回 null 时统一转换为参数异常，避免静默失败。</p>
 */
public abstract class JQuickBIFunctionProvider extends JQuickBaseFunctionFunctionProvider {

    protected final JQuickExpressionFunctions functions = new JQuickExpressionFunctions();

    protected JQuickBIFunctionProvider(String methodName, String description) {
        super(methodName, description);
    }

    protected Object requireResult(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("函数 " + getMethodName() + " 参数非法");
        }
        return value;
    }
}
