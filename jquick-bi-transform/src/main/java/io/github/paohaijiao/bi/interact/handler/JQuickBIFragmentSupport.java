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
package io.github.paohaijiao.bi.interact.handler;

import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 局部节点构造。只通过 core 的节点工厂 SPI 取用 AST 实现，本模块不创建节点类。
 *
 * <p>线程安全：每次调用均创建独立节点，不持有可变共享状态。</p>
 */
public final class JQuickBIFragmentSupport {

    private JQuickBIFragmentSupport() {
    }

    /**
     * 构造下钻结果的局部节点
     */
    public static List<JQuickHtmlNode> drillFragment(String targetId, String dimension, String value) {
        java.util.Optional<JQuickHtmlNodeFactory> found =
                JQuickSpiRegistry.highest(JQuickHtmlNodeFactory.class);
        if (found == null || !found.isPresent()) {
            return Collections.emptyList();
        }
        JQuickHtmlNodeFactory factory = found.get();
        JQuickHtmlNode root = factory.createElement("div");
        factory.setAttribute(root, "id", targetId);
        factory.setAttribute(root, "class", "jquick-interact-fragment jquick-drill-fragment");
        appendText(factory, root, "span", "jquick-drill-dimension", dimension);
        appendText(factory, root, "span", "jquick-drill-value", value == null ? "" : value);
        List<JQuickHtmlNode> result = new ArrayList<JQuickHtmlNode>();
        result.add(root);
        return result;
    }

    private static void appendText(JQuickHtmlNodeFactory factory, JQuickHtmlNode parent, String tag, String cssClass, String text) {
        JQuickHtmlNode node = factory.createElement(tag);
        factory.setAttribute(node, "class", cssClass);
        factory.appendChild(node, factory.createText(text));
        factory.appendChild(parent, node);
    }
}
