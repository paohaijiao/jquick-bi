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
package io.github.paohaijiao.bi.designer.support;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用画布元素。
 */
@Data
public final class JQuickBITestElement implements JQuickCanvasElement {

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
     * 创建元素。
     *
     * @param id          标识
     * @param elementType 类型
     */
    public JQuickBITestElement(String id, JQuickElementType elementType) {
        this.id = id;
        this.elementType = elementType == null ? JQuickElementType.CUSTOM : elementType;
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

    @Override
    public boolean isLocked() {
        return locked;
    }

    @Override
    public String getParentId() {
        return parentId;
    }

    @Override
    public JQuickBinding getBinding() {
        return binding;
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
        this.style = style == null ? new JQuickStyleDeclaration() : style;
    }

    @Override
    public Map<String, Object> getProperties() {
        return Collections.unmodifiableMap(properties);
    }

    /**
     * 设置扩展属性。
     *
     * @param properties 扩展属性
     */
    public void setProperties(Map<String, Object> properties) {
        this.properties = properties == null
                ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(properties);
    }
}
