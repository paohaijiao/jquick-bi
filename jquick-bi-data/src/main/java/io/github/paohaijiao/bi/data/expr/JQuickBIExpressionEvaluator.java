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
package io.github.paohaijiao.bi.data.expr;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickEvaluator;
import io.github.paohaijiao.bi.core.expr.JQuickExpressionEvaluator;

import java.util.Map;

/**
 * 自研表达式求值适配实现。保留数据模块 SPI 名称，实际求值委托核心表达式引擎。
 */
@Priority(100)
public class JQuickBIExpressionEvaluator implements JQuickEvaluator {

    private final JQuickExpressionEvaluator delegate = new JQuickExpressionEvaluator();

    @Override
    public Object evaluate(String source, Map<String, Object> variables, JQuickBIContext context) {
        return delegate.evaluate(source, variables, context);
    }

    /**
     * 求值表达式文本。
     *
     * @param source    表达式文本
     * @param variables 变量映射
     * @return 求值结果
     */
    public Object evaluate(String source, Map<String, Object> variables) {
        if (source == null || source.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        }
        return delegate.evaluate(source, variables, null);
    }
}
