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
package io.github.paohaijiao.bi.interact.link;
import lombok.Data;

/**
 * 下钻解析结果。
 *
 * <p>线程安全：实例构造完成后不再修改。</p>
 */
@Data
public final class JQuickBIDrillResolution {

    private final String hierarchy;

    private final String dimension;

    private final int level;

    private final String value;

    /**
     * 构造下钻解析结果
     */
    public JQuickBIDrillResolution(String hierarchy, String dimension, int level, String value) {
        this.hierarchy = hierarchy;
        this.dimension = dimension;
        this.level = level;
        this.value = value;
    }

}
