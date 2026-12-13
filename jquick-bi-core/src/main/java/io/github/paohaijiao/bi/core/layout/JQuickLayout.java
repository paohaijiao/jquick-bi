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
package io.github.paohaijiao.bi.core.layout;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;

import java.util.List;

/**
 * 布局策略 SPI。绝对定位、栅格、流式三类实现由数据模块注册，设计器经此接口使用布局能力。
 *
 * <p>线程安全：实现需无状态或线程安全，供服务端并发调用。</p>
 */
public interface JQuickLayout {

    /**
     * 返回策略标识。
     *
     * @return 策略标识
     */
    String getId();

    /**
     * 返回策略类型。
     *
     * @return 策略类型
     */
    JQuickLayoutType getType();

    /**
     * 计算元素占位矩形。
     *
     * @param element 画布元素，不可为 null
     * @return 占位矩形
     * @throws io.github.paohaijiao.bi.core.exception.JQuickBIException 元素尺寸非法
     */
    JQuickRect calculateBounds(JQuickCanvasElement element);

    /**
     * 校验元素放置是否合法。越界、重叠与非法嵌套由实现按策略判定。
     *
     * @param element 待放置元素
     * @param canvas  目标画布
     * @return 允许放置返回 true
     * @throws io.github.paohaijiao.bi.core.exception.JQuickBIException 画布或元素为空
     */
    boolean validatePlacement(JQuickCanvasElement element, JQuickCanvas canvas);

    /**
     * 计算画布中全部元素的占位矩形。
     *
     * @param canvas 画布，不可为 null
     * @return 占位矩形清单
     */
    List<JQuickRect> calculateOccupancy(JQuickCanvas canvas);

    /**
     * 判断两个占位矩形是否重叠。左闭右开边界相接不算重叠。
     *
     * @param first  第一个矩形
     * @param second 第二个矩形
     * @return 重叠返回 true
     */
    default boolean overlaps(JQuickRect first, JQuickRect second) {
        return first != null && first.intersects(second);
    }

    /**
     * 把坐标吸附到策略约定的网格。默认实现保持原值，栅格策略覆盖该方法。
     *
     * @param value 原始坐标
     * @return 吸附后的坐标
     */
    default int snapToGrid(int value) {
        return value;
    }
}
