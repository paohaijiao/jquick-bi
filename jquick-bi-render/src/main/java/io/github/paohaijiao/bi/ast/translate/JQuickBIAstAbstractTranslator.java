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
package io.github.paohaijiao.bi.ast.translate;

import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import io.github.paohaijiao.bi.core.spi.element.JQuickComponentTranslator;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 通用翻译器公共逻辑。所有节点都从 AST 元素定义创建。
 */
public abstract class JQuickBIAstAbstractTranslator implements JQuickComponentTranslator {

    /**
     * 校验翻译入参
     */
    protected void require(JQuickCanvasElement element, JQuickBIContext context) {
        if (element == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布元素与 BI 上下文不能为 null");
        }
    }

    /**
     * 创建元素并套用画布标识、样式与尺寸
     */
    protected JQuickBIAstElement root(String tag, JQuickCanvasElement element, JQuickBIContext context) {
        JQuickBIAstElement root = JQuickBIAstElement.create(tag, context, null, false);
        if (element.getId() != null) {
            root.setAttribute("id", element.getId());
        }
        Map<String, Object> properties = properties(element);
        Object className = first(properties, "class", "className");
        if (className != null) {
            root.setAttribute("class", className);
        }
        JQuickStyleDeclaration declaration = element.getStyle();
        if (declaration != null && !declaration.isEmpty()) {
            for (Map.Entry<String, Object> entry : declaration.getProperties().entrySet()) {
                root.setStyle(entry.getKey(), entry.getValue());
            }
        }
        if (element.getWidth() > 0) {
            root.setStyle("width", element.getWidth() + "px");
        }
        if (element.getHeight() > 0) {
            root.setStyle("height", element.getHeight() + "px");
        }
        return root;
    }

    /**
     * 合并画布属性与绑定选项，绑定选项优先
     */
    protected Map<String, Object> properties(JQuickCanvasElement element) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        if (element.getProperties() != null) {
            result.putAll(element.getProperties());
        }
        if (element.getBinding() != null && element.getBinding().getOptions() != null) {
            result.putAll(element.getBinding().getOptions());
        }
        return result;
    }

    /**
     * 按候选键顺序返回第一个非空属性
     */
    protected Object first(Map<String, Object> properties, String... keys) {
        for (String key : keys) {
            Object value = properties.get(key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    /**
     * 按候选键顺序返回第一个非空文本
     */
    protected String text(Map<String, Object> properties, String... keys) {
        Object value = first(properties, keys);
        return value == null ? "" : String.valueOf(value);
    }
}
