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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementRegistry;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstText;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.Map;

/**
 * 筛选器元素到 AST 的翻译器。控件类型取自元素属性，元素清单决定可用标签。
 */
@Priority(200)
public class JQuickBIAstFilterTranslator extends JQuickBIAstAbstractTranslator {

    @Override
    public String getId() {
        return "jquick-bi-ast-filter";
    }

    @Override
    public boolean supports(JQuickCanvasElement element) {
        return element != null && element.getElementType() == JQuickElementType.FILTER;
    }

    @Override
    public JQuickHtmlNode translate(JQuickCanvasElement element, JQuickBIDataSet dataSet, JQuickBIContext context) {
        require(element, context);
        Map<String, Object> properties = properties(element);
        String control = text(properties, "control", "controlType", "type").toLowerCase();
        String tag = "comboBoxField";
        if ("checkbox".equals(control)) {
            tag = "checkbox";
        } else if ("textarea".equalsIgnoreCase(control)) {
            tag = "textArea";
        }
        JQuickBIAstElement root = root(tag, element, context);
        if ("checkbox".equals(control)
                && JQuickBIAstElementRegistry.supported().contains(root.getTag())) {
            root.setAttribute("checked", Boolean.valueOf(text(properties, "checked", "value")));
        }
        if (!root.isCreationBlocked()) {
            root.appendChild(new JQuickBIAstText(text(properties, "text", "label", "title")));
        }
        return root;
    }
}
