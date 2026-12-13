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

import java.util.List;

/**
 * 层级下钻。
 *
 * <p>线程安全：实现需保证读取方法返回不可变视图。</p>
 */
public interface JQuickHierarchy {

    /**
     * 返回层级名称。
     *
     * @return 层级名称
     */
    String getName();

    /**
     * 返回按从粗到细排列的维度名称清单。
     *
     * @return 维度名称不可变清单
     */
    List<String> getDimensionNames();
}
