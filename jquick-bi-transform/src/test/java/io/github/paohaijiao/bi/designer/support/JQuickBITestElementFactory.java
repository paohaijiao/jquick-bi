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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import io.github.paohaijiao.bi.core.spi.element.JQuickCanvasElementFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用元素构造实现。
 */
@Priority(100)
public final class JQuickBITestElementFactory implements JQuickCanvasElementFactory {

    @Override
    public String getId() {
        return "jquick-designer-test-element-factory";
    }

    @Override
    public JQuickCanvasElement create(Map<String, Object> spec) {
        if (spec == null || spec.get("id") == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素描述缺少标识");
        }
        Object type = spec.get("elementType");
        JQuickElementType elementType = type == null
                ? JQuickElementType.CUSTOM : JQuickElementType.valueOf(String.valueOf(type));
        JQuickBITestElement element = new JQuickBITestElement(String.valueOf(spec.get("id")), elementType);
        element.setX(number(spec.get("x")));
        element.setY(number(spec.get("y")));
        int width = number(spec.get("width"));
        int height = number(spec.get("height"));
        element.setWidth(width <= 0 ? 100 : width);
        element.setHeight(height <= 0 ? 60 : height);
        element.setzIndex(number(spec.get("zIndex")));
        Object parent = spec.get("parentId");
        element.setParentId(parent == null ? null : String.valueOf(parent));
        Object visible = spec.get("visible");
        element.setVisible(visible == null || Boolean.parseBoolean(String.valueOf(visible)));
        Object locked = spec.get("locked");
        element.setLocked(Boolean.parseBoolean(String.valueOf(locked)));
        Object styles = spec.get("styleProperties");
        element.setStyle(new JQuickStyleDeclaration(styles instanceof Map
                ? (Map<String, Object>) styles : new LinkedHashMap<String, Object>()));
        Object properties = spec.get("properties");
        element.setProperties(properties instanceof Map
                ? (Map<String, Object>) properties : new LinkedHashMap<String, Object>());
        return element;
    }

    private static int number(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException failure) {
            return 0;
        }
    }
}
