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
package io.github.paohaijiao.bi.ast.factory;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstNode;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstRaw;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstText;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;

/**
 * AST 节点工厂。外部模块只通过该工厂构建节点，不直接实现节点类型。
 */
@Priority(50)
public class JQuickBIAstNodeFactory implements JQuickHtmlNodeFactory {

    @Override
    public String getId() {
        return "jquick-bi-ast";
    }

    @Override
    public JQuickHtmlNode createElement(String tagName) {
        return JQuickBIAstElement.create(tagName, null, null, false);
    }

    @Override
    public JQuickHtmlNode createText(String text) {
        return new JQuickBIAstText(text);
    }

    @Override
    public JQuickHtmlNode createRaw(String html) {
        return new JQuickBIAstRaw(html);
    }

    @Override
    public void appendChild(JQuickHtmlNode parent, JQuickHtmlNode child) {
        if (!(parent instanceof JQuickBIAstNode) || !(child instanceof JQuickBIAstNode)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "只能通过 AST 工厂挂接 AST 节点");
        }
        ((JQuickBIAstNode) parent).appendChild((JQuickBIAstNode) child);
    }

    @Override
    public void setAttribute(JQuickHtmlNode node, String name, Object value) {
        if (!(node instanceof JQuickBIAstElement)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "只有元素节点支持设置属性");
        }
        ((JQuickBIAstElement) node).setAttribute(name, value);
    }
}
