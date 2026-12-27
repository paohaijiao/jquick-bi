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
package io.github.paohaijiao.bi.server;

import io.github.paohaijiao.bi.core.render.JQuickHtmlDocument;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试中由 AST 层位置提供的页面文档替身。
 */
@Data
public class JQuickBITestHtmlDocument implements JQuickHtmlDocument {

    private final List<JQuickHtmlNode> bodyNodes = new ArrayList<JQuickHtmlNode>();
    private String title;
    private String sourceEntry;

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public void addBodyNode(JQuickHtmlNode node) {
        if (node == null) {
            throw new IllegalArgumentException("节点不能为 null");
        }
        bodyNodes.add(node);
    }

    @Override
    public void addSourceEntry(String url) {
        this.sourceEntry = url;
    }

    public int bodyNodeCount() {
        return bodyNodes.size();
    }

    @Override
    public String getNodeName() {
        return "html";
    }

    @Override
    public void render(StringBuilder out) {
        out.append("<html><head><title>").append(title).append("</title></head><body>");
        for (JQuickHtmlNode node : bodyNodes) {
            node.render(out);
        }
        out.append("<a data-source-code=\"").append(sourceEntry).append("\">Source</a>");
        out.append("</body></html>");
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }
}
