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
package io.github.paohaijiao.bi.ast;

import io.github.paohaijiao.bi.ast.node.*;
import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstHtmlMode;
import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializer;
import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializerConfig;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AST 节点与序列化测试。
 */
public class JQuickBIAstNodeTest {

    @Test
    public void textNodeEscapesHtml() {
        JQuickBIAstElement span = JQuickBIAstElement.create("span");
        span.appendChild(new JQuickBIAstText("<script>&"));
        assertEquals("<span>&lt;script&gt;&amp;</span>", span.toString());
    }

    @Test
    public void commentAndRawNodesRenderByTheirRules() {
        JQuickBIAstFragment fragment = new JQuickBIAstFragment();
        fragment.appendChild(new JQuickBIAstComment("a--b>"));
        fragment.appendChild(new JQuickBIAstRaw("<b>ok</b>"));
        assertEquals("<!--a- -b&gt;--><b>ok</b>", fragment.toString());
    }

    @Test
    public void selfClosingTagHonorsOutputMode() {
        JQuickBIAstElement br = JQuickBIAstElement.create("br");
        assertEquals("<br>", br.toString());
        JQuickBIAstSerializerConfig xhtml = JQuickBIAstSerializerConfig.builder()
                .mode(JQuickBIAstHtmlMode.XHTML).build();
        assertEquals("<br />", JQuickBIAstSerializer.render(br, null, xhtml));
    }

    @Test
    public void attributeOrderIsStable() {
        JQuickBIAstElement div = JQuickBIAstElement.create("div");
        div.setAttribute("data-x", "v");
        div.setAttribute("class", "c");
        div.setAttribute("id", "n");
        assertEquals("<div id=\"n\" class=\"c\" data-x=\"v\"></div>", div.toString());
    }

    @Test
    public void prettyModeIndentsChildren() {
        JQuickBIAstElement div = JQuickBIAstElement.create("div");
        JQuickBIAstElement span = JQuickBIAstElement.create("span");
        span.appendChild(new JQuickBIAstText("x"));
        div.appendChild(span);
        assertEquals("<div>\n  <span>x</span>\n</div>",
                JQuickBIAstSerializer.toPrettyString(div, null,
                        JQuickBIAstSerializerConfig.defaultConfig()));
    }

    @Test
    public void treeOperationsSupportInsertFindRemoveAndClone() {
        JQuickBIAstElement parent = JQuickBIAstElement.create("div");
        JQuickBIAstElement first = JQuickBIAstElement.create("span");
        first.setAttribute("id", "first");
        JQuickBIAstElement second = JQuickBIAstElement.create("span");
        second.setAttribute("class", "second");
        parent.appendChild(first);
        parent.insertBefore(second, first);

        assertEquals(Arrays.asList(second, first), parent.getChildren());
        assertSame(first, parent.findById("first"));
        assertEquals(2, parent.findByTag("span").size());
        assertEquals(1, parent.findByClass("second").size());

        JQuickBIAstNode copy = parent.clone();
        assertNotSame(parent, copy);
        assertEquals(2, copy.getChildren().size());

        second.remove();
        assertEquals(1, parent.getChildren().size());
        assertSame(parent, first.getParent());
    }

    @Test
    public void documentRendersHeadBodyAndSourceEntry() {
        JQuickBIAstHtmlDocument document = new JQuickBIAstHtmlDocument();
        document.setTitle("BI");
        document.addSourceEntry("app.js");
        JQuickBIAstElement body = JQuickBIAstElement.create("div");
        body.appendChild(new JQuickBIAstText("hello"));
        document.addBodyNode(body);

        String html = document.toString();
        assertTrue(html.startsWith("<!DOCTYPE html><html>"));
        assertTrue(html.contains("<title>BI</title>"));
        assertTrue(html.contains("<script src=\"app.js\"></script>"));
        assertTrue(html.contains("<div>hello</div>"));
    }
}
