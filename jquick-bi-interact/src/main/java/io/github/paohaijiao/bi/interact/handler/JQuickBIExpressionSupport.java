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
package io.github.paohaijiao.bi.interact.handler;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.expr.JQuickExpressions;

import java.util.Map;

/**
 * 筛选表达式适配。表达式对象来自请求或由 core 表达式入口校验构造，本模块不生成数据源查询条件。
 *
 * <p>线程安全：静态适配，不持有可变共享状态。</p>
 */
public final class JQuickBIExpressionSupport {

    private JQuickBIExpressionSupport() {
    }

    /**
     * 生成筛选表达式
     */
    public static JQuickExpression expressionOf(Map<String, Object> params) {
        Object carried = params.get("expression");
        if (carried instanceof JQuickExpression) {
            return (JQuickExpression) carried;
        }
        Object source = params.get("expressionSource");
        if (source == null) {
            return null;
        }
        String text = String.valueOf(source);
        try {
            return JQuickExpressions.parse(text);
        } catch (JQuickBIException failure) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "筛选表达式源文本不合法: " + failure.getMessage());
        }
    }

    /**
     * 生成字段取值形式的简单表达式
     */
    public static JQuickExpression simple(String field, String operator) {
        return new JQuickBILiteralExpression(field + ":" + operator);
    }
}
