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
package io.github.paohaijiao.bi.data.canvas;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 画布元素领域实现。位置与尺寸以父元素为参照，根元素以画布为参照。
 */
@Data
public class JQuickBICanvasElement implements JQuickCanvasElement {

    private String id;

    private JQuickElementType elementType = JQuickElementType.CUSTOM;

    private int x;

    private int y;

    private int width = 1;

    private int height = 1;

    private int zIndex;

    private boolean visible = true;

    private boolean locked;

    private String parentId;

    private JQuickBinding binding;

    private JQuickStyleDeclaration style = new JQuickStyleDeclaration();

    private Map<String, Object> properties = new LinkedHashMap<String, Object>();

    public JQuickBICanvasElement() {
    }

    public JQuickBICanvasElement(String id, JQuickElementType elementType, int x, int y, int width, int height, int zIndex) {
        setId(id);
        setElementType(elementType);
        setX(x);
        setY(y);
        setWidth(width);
        setHeight(height);
        setzIndex(zIndex);
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素标识不能为空");
        }
        this.id = id;
    }

    @Override
    public JQuickElementType getElementType() {
        return elementType;
    }

    public void setElementType(JQuickElementType elementType) {
        if (elementType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素类型不能为 null");
        }
        this.elementType = elementType;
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
        if (width <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "元素宽度必须大于 0: " + width);
        }
        this.width = width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void setHeight(int height) {
        if (height <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "元素高度必须大于 0: " + height);
        }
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

    public void setStyle(JQuickStyleDeclaration style) {
        this.style = style == null ? new JQuickStyleDeclaration() : style;
    }

    @Override
    public Map<String, Object> getProperties() {
        return Collections.unmodifiableMap(properties);
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(properties);
    }

    public void setProperty(String name, Object value) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "属性名不能为空");
        }
        properties.put(name, value);
    }

    public Object removeProperty(String name) {
        return properties.remove(name);
    }

    /**
     * 复制元素并分配新标识。
     *
     * @param newId 新元素标识
     * @return 元素副本
     */
    public JQuickBICanvasElement copy(String newId) {
        JQuickBICanvasElement copy = new JQuickBICanvasElement(newId, elementType, x, y, width, height, zIndex);
        copy.visible = visible;
        copy.locked = false;
        copy.parentId = parentId;
        copy.binding = binding;
        copy.style = new JQuickStyleDeclaration(style.getProperties());
        copy.properties = new LinkedHashMap<String, Object>(properties);
        return copy;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JQuickCanvasElement)) {
            return false;
        }
        JQuickCanvasElement that = (JQuickCanvasElement) other;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    @Override
    public String toString() {
        return "JQuickBICanvasElement{id=" + id + ", type=" + elementType + ", parent=" + parentId + '}';
    }
}
