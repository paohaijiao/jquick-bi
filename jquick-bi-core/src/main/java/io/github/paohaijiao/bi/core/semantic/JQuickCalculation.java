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
package io.github.paohaijiao.bi.core.semantic;

import io.github.paohaijiao.bi.core.expr.JQuickExpression;

import java.util.List;

/**
 * 计算字段。
 *
 * <p>线程安全：实现需保证读取方法返回不可变视图。</p>
 */
public interface JQuickCalculation {

    /**
     * 返回计算字段名。
     *
     * @return 字段名
     */
    String getName();

    /**
     * 返回计算表达式。
     *
     * @return 表达式
     */
    JQuickExpression getExpression();

    /**
     * 返回依赖的字段或指标名称清单。
     *
     * @return 依赖清单不可变视图
     */
    List<String> getDependencies();
}
