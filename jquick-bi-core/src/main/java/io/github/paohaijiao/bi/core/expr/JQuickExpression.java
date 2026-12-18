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
 * 表达式源文本持有者。解析与求值由表达式引擎处理，本契约只保存源文本。
 *
 * <p>线程安全：实现需保证源文本构造后不再变化。</p>
 */
public interface JQuickExpression {

    /**
     * 返回表达式源文本。
     *
     * @return 源文本
     */
    String getSource();

    /**
     * 返回表达式是否已完成解析。
     *
     * @return 源文本非空返回 true
     */
    default boolean isParsed() {
        String source = getSource();
        return source != null && !source.trim().isEmpty();
    }
}
