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
package io.github.paohaijiao.bi.core.canvas;

import io.github.paohaijiao.bi.core.expr.JQuickExpression;

import java.util.Map;

/**
 * 画布元素的数据绑定。
 *
 * <p>线程安全：实现需保证读取方法返回不可变视图。</p>
 */
public interface JQuickBinding {

    /**
     * 返回被引用的数据集定义标识。
     *
     * @return 数据集定义标识
     */
    String getDataSetDefinitionId();

    /**
     * 返回被引用的语义字段名称。
     *
     * @return 字段名称
     */
    String getField();

    /**
     * 返回绑定的参数名称。
     *
     * @return 参数名称
     */
    String getParameterName();

    /**
     * 返回绑定表达式。
     *
     * @return 表达式，未设置时返回 null
     */
    JQuickExpression getExpression();

    /**
     * 返回绑定附加选项。
     *
     * @return 只读选项映射
     */
    Map<String, Object> getOptions();
}
