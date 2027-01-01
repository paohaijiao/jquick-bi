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
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试中由 AST 层位置提供的节点替身。
 */
@Data
public class JQuickBITestNode implements JQuickHtmlNode {

    private final String name;
    private final boolean raw;
    private final String text;
    private final Map<String, Object> attributes = new LinkedHashMap<String, Object>();
    private final List<JQuickHtmlNode> children = new ArrayList<JQuickHtmlNode>();

    public JQuickBITestNode(String name, boolean raw, String text) {
        this.name = name;
        this.raw = raw;
        this.text = text == null ? "" : text;
    }

    @Override
    public String getNodeName() {
        return name;
    }

    @Override
    public void render(StringBuilder out) {
        if ("#text".equals(name)) {
            out.append(raw ? text : escape(text));
            return;
        }
        if ("#raw".equals(name)) {
            out.append(text);
            return;
        }
        out.append('<').append(name);
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            out.append(' ').append(entry.getKey()).append("=\"")
                    .append(escape(String.valueOf(entry.getValue()))).append('"');
        }
        out.append('>');
        for (JQuickHtmlNode child : children) {
            child.render(out);
        }
        out.append("</").append(name).append('>');
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }

    private static String escape(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '&') {
                out.append("&amp;");
            } else if (ch == '<') {
                out.append("&lt;");
            } else if (ch == '>') {
                out.append("&gt;");
            } else if (ch == '"') {
                out.append("&quot;");
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }
}
