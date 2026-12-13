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

import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;

import java.util.Map;

/**
 * 画布元素。
 *
 * <p>线程安全：实现需保证领域操作在所属画布的写入边界内执行。</p>
 */
public interface JQuickCanvasElement {

    /**
     * 返回元素唯一标识。
     *
     * @return 元素标识
     */
    String getId();

    /**
     * 返回元素类型。
     *
     * @return 元素类型
     */
    JQuickElementType getElementType();

    /**
     * 返回横向逻辑坐标。
     *
     * @return 横坐标
     */
    int getX();

    /**
     * 设置横向逻辑坐标。
     *
     * @param x 横坐标
     */
    void setX(int x);

    /**
     * 返回纵向逻辑坐标。
     *
     * @return 纵坐标
     */
    int getY();

    /**
     * 设置纵向逻辑坐标。
     *
     * @param y 纵坐标
     */
    void setY(int y);

    /**
     * 返回元素宽度。
     *
     * @return 宽度
     */
    int getWidth();

    /**
     * 设置元素宽度。
     *
     * @param width 宽度，需为正数
     */
    void setWidth(int width);

    /**
     * 返回元素高度。
     *
     * @return 高度
     */
    int getHeight();

    /**
     * 设置元素高度。
     *
     * @param height 高度，需为正数
     */
    void setHeight(int height);

    /**
     * 返回层级序号，数值越大越靠前。
     *
     * @return 层级序号
     */
    int getzIndex();

    /**
     * 设置层级序号。
     *
     * @param zIndex 层级序号
     */
    void setzIndex(int zIndex);

    /**
     * 返回元素是否可见。
     *
     * @return 可见返回 true
     */
    boolean isVisible();

    /**
     * 返回元素是否锁定。
     *
     * @return 锁定返回 true
     */
    boolean isLocked();

    /**
     * 返回父元素标识。
     *
     * @return 父元素标识，根元素返回 null
     */
    String getParentId();

    /**
     * 返回数据绑定配置。
     *
     * @return 数据绑定，未设置时返回 null
     */
    JQuickBinding getBinding();

    /**
     * 返回元素样式声明。
     *
     * @return 样式声明
     */
    JQuickStyleDeclaration getStyle();

    /**
     * 返回元素扩展属性。
     *
     * @return 只读属性映射
     */
    Map<String, Object> getProperties();
}
