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
package io.github.paohaijiao.bi.interact.handler;

import io.github.paohaijiao.bi.core.expr.JQuickExpression;

/**
 * 简单筛选表达式。仅描述筛选字段与取值方式，不生成数据源查询条件。
 *
 * <p>线程安全：实例构造完成后不再修改。</p>
 */
public final class JQuickBILiteralExpression implements JQuickExpression {

    private final String source;

    /**
     * 构造简单筛选表达式。
     *
     * @param source 表达式源文本，不可为空
     */
    public JQuickBILiteralExpression(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("表达式源文本不能为空");
        }
        this.source = source;
    }

    @Override
    public String getSource() {
        return source;
    }

}
