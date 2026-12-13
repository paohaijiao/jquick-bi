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
package io.github.paohaijiao.bi.core.layout.support;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 画布元素测试实现。
 */
public class JQuickTestCanvasElement implements JQuickCanvasElement {

    private String id;
    private JQuickElementType elementType;
    private int x;
    private int y;
    private int width;
    private int height;
    private int zIndex;
    private boolean visible = true;
    private boolean locked;
    private String parentId;
    private JQuickBinding binding;
    private JQuickStyleDeclaration style = new JQuickStyleDeclaration();
    private Map<String, Object> properties = new LinkedHashMap<String, Object>();

    /**
     * 构造测试元素。
     *
     * @param id   元素标识
     * @param type 元素类型
     * @param x    横坐标
     * @param y    纵坐标
     * @param w    宽度
     * @param h    高度
     */
    public JQuickTestCanvasElement(String id, JQuickElementType type, int x, int y, int w, int h) {
        this.id = id;
        this.elementType = type;
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public JQuickElementType getElementType() {
        return elementType;
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public void setX(int x) {
        this.x = x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public void setY(int y) {
        this.y = y;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public void setWidth(int width) {
        this.width = width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public int getzIndex() {
        return zIndex;
    }

    @Override
    public void setzIndex(int zIndex) {
        this.zIndex = zIndex;
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    /**
     * 设置可见性。
     *
     * @param visible 可见性
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public boolean isLocked() {
        return locked;
    }

    /**
     * 设置锁定状态。
     *
     * @param locked 锁定状态
     */
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    @Override
    public String getParentId() {
        return parentId;
    }

    /**
     * 设置父元素标识。
     *
     * @param parentId 父元素标识
     */
    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    @Override
    public JQuickBinding getBinding() {
        return binding;
    }

    /**
     * 设置数据绑定。
     *
     * @param binding 数据绑定
     */
    public void setBinding(JQuickBinding binding) {
        this.binding = binding;
    }

    @Override
    public JQuickStyleDeclaration getStyle() {
        return style;
    }

    /**
     * 设置样式声明。
     *
     * @param style 样式声明
     */
    public void setStyle(JQuickStyleDeclaration style) {
        this.style = style;
    }

    @Override
    public Map<String, Object> getProperties() {
        return Collections.unmodifiableMap(properties);
    }

    /**
     * 追加扩展属性。
     *
     * @param key   属性名
     * @param value 属性值
     */
    public void putProperty(String key, Object value) {
        properties.put(key, value);
    }
}
