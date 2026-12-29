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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 屏幕坐标与画布逻辑坐标换算。换算为纯函数，不读取 DOM 或画布状态。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBICanvasCoordinate {

    private JQuickBICanvasCoordinate() {
    }

    /**
     * 屏幕坐标转换为画布逻辑坐标
     */
    public static JQuickBICanvasPoint toCanvas(int screenX, int screenY, int containerX, int containerY, int scrollLeft, int scrollTop, double scale) {
        requireScale(scale);
        int x = (int) Math.round((screenX - containerX + scrollLeft) / scale);
        int y = (int) Math.round((screenY - containerY + scrollTop) / scale);
        return new JQuickBICanvasPoint(x, y);
    }

    /**
     * 画布逻辑坐标转换为屏幕坐标
     */
    public static JQuickBICanvasPoint toScreen(int canvasX, int canvasY, int containerX, int containerY, int scrollLeft, int scrollTop, double scale) {
        requireScale(scale);
        int x = (int) Math.round(canvasX * scale + containerX - scrollLeft);
        int y = (int) Math.round(canvasY * scale + containerY - scrollTop);
        return new JQuickBICanvasPoint(x, y);
    }

    private static void requireScale(double scale) {
        if (scale <= 0 || Double.isNaN(scale) || Double.isInfinite(scale)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "画布缩放比必须大于 0: " + scale);
        }
    }
}
