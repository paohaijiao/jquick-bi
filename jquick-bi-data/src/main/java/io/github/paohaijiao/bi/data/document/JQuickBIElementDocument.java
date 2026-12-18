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
package io.github.paohaijiao.bi.data.document;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 画布元素的持久化表示。
 */
@Data
public class JQuickBIElementDocument {

    private String id;

    private JQuickElementType elementType;

    private int x;

    private int y;

    private int width;

    private int height;

    private int zIndex;

    private boolean visible;

    private boolean locked;

    private String parentId;

    private JQuickBIBindingDocument binding;

    private Map<String, Object> styleProperties = new LinkedHashMap<String, Object>();

    private Map<String, Object> properties = new LinkedHashMap<String, Object>();

    public JQuickBIElementDocument() {
    }

    public static JQuickBIElementDocument fromElement(JQuickCanvasElement element) {
        JQuickBIElementDocument document = new JQuickBIElementDocument();
        document.id = element.getId();
        document.elementType = element.getElementType();
        document.x = element.getX();
        document.y = element.getY();
        document.width = element.getWidth();
        document.height = element.getHeight();
        document.zIndex = element.getzIndex();
        document.visible = element.isVisible();
        document.locked = element.isLocked();
        document.parentId = element.getParentId();
        document.binding = JQuickBIBindingDocument.fromBinding(element.getBinding());
        document.styleProperties = new LinkedHashMap<String, Object>(element.getStyle().getProperties());
        document.properties = new LinkedHashMap<String, Object>(element.getProperties());
        return document;
    }

    public JQuickBICanvasElement toElement() {
        JQuickBICanvasElement element = new JQuickBICanvasElement(
                id, elementType, x, y, width, height, zIndex);
        element.setVisible(visible);
        element.setLocked(locked);
        element.setParentId(parentId);
        element.setBinding(binding == null ? null : binding.toBinding());
        element.setStyle(new io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration(styleProperties));
        element.setProperties(properties);
        return element;
    }

    public int getzIndex() {
        return zIndex;
    }

    public void setzIndex(int zIndex) {
        this.zIndex = zIndex;
    }

    public void setStyleProperties(Map<String, Object> styleProperties) {
        this.styleProperties = styleProperties == null
                ? new LinkedHashMap<String, Object>()
                : new LinkedHashMap<String, Object>(styleProperties);
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties == null
                ? new LinkedHashMap<String, Object>()
                : new LinkedHashMap<String, Object>(properties);
    }
}
