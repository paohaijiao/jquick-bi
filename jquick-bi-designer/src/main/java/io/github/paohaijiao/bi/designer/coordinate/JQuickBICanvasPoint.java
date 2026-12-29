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
package io.github.paohaijiao.bi.designer.coordinate;
import lombok.Data;

/**
 * 坐标点。
 *
 * <p>线程安全：实例不可变。</p>
 */
@Data
public final class JQuickBICanvasPoint {

    private final int x;

    private final int y;

    /**
     * 构造坐标点。
     *
     * @param x 横坐标
     * @param y 纵坐标
     */
    public JQuickBICanvasPoint(int x, int y) {
        this.x = x;
        this.y = y;
    }

}
