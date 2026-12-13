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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 布局矩形。宽度与高度必须为正数，边界判断使用左闭右开区间。
 *
 * <p>线程安全：实例字段可变由调用方约束；作为返回值时可安全读取。</p>
 */
public class JQuickRect {

    private int x;
    private int y;
    private int width;
    private int height;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickRect() {
    }

    /**
     * 构造矩形。
     *
     * @param x      横坐标
     * @param y      纵坐标
     * @param width  宽度，需大于 0
     * @param height 高度，需大于 0
     * @throws JQuickBIException 尺寸非正数
     */
    public JQuickRect(int x, int y, int width, int height) {
        setX(x);
        setY(y);
        setWidth(width);
        setHeight(height);
    }

    /**
     * 返回横坐标。
     *
     * @return 横坐标
     */
    public int getX() {
        return x;
    }

    /**
     * 设置横坐标。
     *
     * @param x 横坐标
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * 返回纵坐标。
     *
     * @return 纵坐标
     */
    public int getY() {
        return y;
    }

    /**
     * 设置纵坐标。
     *
     * @param y 纵坐标
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * 返回宽度。
     *
     * @return 宽度
     */
    public int getWidth() {
        return width;
    }

    /**
     * 设置宽度。
     *
     * @param width 宽度，需大于 0
     */
    public void setWidth(int width) {
        if (width <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "矩形宽度必须大于 0: " + width);
        }
        this.width = width;
    }

    /**
     * 返回高度。
     *
     * @return 高度
     */
    public int getHeight() {
        return height;
    }

    /**
     * 设置高度。
     *
     * @param height 高度，需大于 0
     */
    public void setHeight(int height) {
        if (height <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "矩形高度必须大于 0: " + height);
        }
        this.height = height;
    }

    /**
     * 判断点是否落在矩形内。
     *
     * @param px 点横坐标
     * @param py 点纵坐标
     * @return 落在内部返回 true
     */
    public boolean contains(int px, int py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /**
     * 判断两个矩形是否存在重叠区域。仅边界相接不视为重叠。
     *
     * @param other 另一个矩形，不可为 null
     * @return 重叠返回 true
     */
    public boolean intersects(JQuickRect other) {
        if (other == null) {
            return false;
        }
        return x < other.x + other.width
                && other.x < x + width
                && y < other.y + other.height
                && other.y < y + height;
    }

    /**
     * 返回两个矩形的并集。
     *
     * @param other 另一个矩形，不可为 null
     * @return 并集矩形
     * @throws JQuickBIException other 为 null
     */
    public JQuickRect union(JQuickRect other) {
        if (other == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "并集参数不能为 null");
        }
        int left = Math.min(x, other.x);
        int top = Math.min(y, other.y);
        int right = Math.max(x + width, other.x + other.width);
        int bottom = Math.max(y + height, other.y + other.height);
        return new JQuickRect(left, top, right - left, bottom - top);
    }

    /**
     * 返回矩形面积。
     *
     * @return 面积
     */
    public long area() {
        return (long) width * height;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JQuickRect)) {
            return false;
        }
        JQuickRect that = (JQuickRect) other;
        return x == that.x && y == that.y && width == that.width && height == that.height;
    }

    @Override
    public int hashCode() {
        int result = x;
        result = 31 * result + y;
        result = 31 * result + width;
        result = 31 * result + height;
        return result;
    }

    @Override
    public String toString() {
        return "JQuickRect{x=" + x + ", y=" + y + ", width=" + width + ", height=" + height + '}';
    }
}
