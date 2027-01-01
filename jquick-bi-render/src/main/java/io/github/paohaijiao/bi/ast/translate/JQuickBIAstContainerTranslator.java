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
import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstText;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.Map;

/**
 * 容器与自定义元素到 AST 的翻译器。
 */
@Priority(200)
public class JQuickBIAstContainerTranslator extends JQuickBIAstAbstractTranslator {

    @Override
    public String getId() {
        return "jquick-bi-ast-container";
    }

    @Override
    public boolean supports(JQuickCanvasElement element) {
        return element != null && (element.getElementType() == JQuickElementType.CONTAINER || element.getElementType() == JQuickElementType.CUSTOM);
    }

    @Override
    public JQuickHtmlNode translate(JQuickCanvasElement element, JQuickBIDataSet dataSet, JQuickBIContext context) {
        require(element, context);
        Map<String, Object> properties = properties(element);
        JQuickBIAstElement root = root("div", element, context);
        String content = text(properties, "text", "value", "content");
        if (!content.isEmpty()) {
            root.appendChild(new JQuickBIAstText(content));
        }
        return root;
    }
}
