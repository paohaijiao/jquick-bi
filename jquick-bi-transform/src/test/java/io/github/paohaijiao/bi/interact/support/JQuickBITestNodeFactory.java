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
package io.github.paohaijiao.bi.interact.support;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;

/**
 * 测试用节点工厂。
 */
@Priority(10)
public final class JQuickBITestNodeFactory implements JQuickHtmlNodeFactory {

    @Override
    public String getId() {
        return "jquick-interact-test-node-factory";
    }

    @Override
    public JQuickHtmlNode createElement(String tagName) {
        return new JQuickBITestNode(tagName);
    }

    @Override
    public JQuickHtmlNode createText(String text) {
        return new JQuickBITestNode(text, true);
    }

    @Override
    public JQuickHtmlNode createRaw(String html) {
        return new JQuickBITestNode("");
    }

    @Override
    public void appendChild(JQuickHtmlNode parent, JQuickHtmlNode child) {
        ((JQuickBITestNode) parent).getChildren().add(child);
    }

    @Override
    public void setAttribute(JQuickHtmlNode node, String name, Object value) {
        ((JQuickBITestNode) node).getAttributes().put(name, value);
    }
}
