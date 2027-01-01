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
package io.github.paohaijiao.bi.visual.support;

import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;

/**
 * 测试中经 SPI 注册的 HTML 节点工厂。
 */
public class JQuickBITestNodeFactory implements JQuickHtmlNodeFactory {

    @Override
    public String getId() {
        return "test-node-factory";
    }

    @Override
    public JQuickHtmlNode createElement(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            throw new IllegalArgumentException("标签名不能为空");
        }
        return new JQuickBITestNode(tagName, false, "");
    }

    @Override
    public JQuickHtmlNode createText(String text) {
        return new JQuickBITestNode("#text", false, text);
    }

    @Override
    public JQuickHtmlNode createRaw(String html) {
        return new JQuickBITestNode("#raw", true, html);
    }

    @Override
    public void appendChild(JQuickHtmlNode parent, JQuickHtmlNode child) {
        if (!(parent instanceof JQuickBITestNode) || child == null) {
            throw new IllegalArgumentException("父节点或子节点非法");
        }
        ((JQuickBITestNode) parent).getChildren().add(child);
    }

    @Override
    public void setAttribute(JQuickHtmlNode node, String name, Object value) {
        if (!(node instanceof JQuickBITestNode) || name == null || value == null) {
            throw new IllegalArgumentException("节点、属性名或属性值非法");
        }
        ((JQuickBITestNode) node).getAttributes().put(name, value);
    }
}
