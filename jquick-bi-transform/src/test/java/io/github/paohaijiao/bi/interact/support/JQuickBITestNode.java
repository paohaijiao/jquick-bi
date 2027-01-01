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

import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 测试用节点实现，验证交互模块只经 core 节点工厂构建局部片段。
 */
@Data
public final class JQuickBITestNode implements JQuickHtmlNode {

    private final String name;

    private final String text;

    private final boolean raw;

    private final Map<String, Object> attributes = new LinkedHashMap<String, Object>();

    private final List<JQuickHtmlNode> children = new ArrayList<JQuickHtmlNode>();

    /**
     * 构造元素节点。
     *
     * @param name 节点名称
     */
    public JQuickBITestNode(String name) {
        this(name, null, false);
    }

    /**
     * 构造文本节点。
     *
     * @param text 文本内容
     */
    public JQuickBITestNode(String text, boolean isText) {
        this("#text", text, false);
    }

    private JQuickBITestNode(String name, String text, boolean raw) {
        this.name = name;
        this.text = text;
        this.raw = raw;
    }

    @Override
    public String getNodeName() {
        return name;
    }

    @Override
    public void render(StringBuilder out) {
        if (out == null) {
            throw new IllegalArgumentException("输出缓冲区不能为 null");
        }
        out.append(toString());
    }

    @Override
    public String toString() {
        if ("#text".equals(name)) {
            return escape(text);
        }
        StringBuilder out = new StringBuilder();
        out.append('<').append(name);
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            out.append(' ').append(entry.getKey()).append("=\"")
                    .append(escape(String.valueOf(entry.getValue()))).append('"');
        }
        out.append('>');
        if (raw) {
            out.append(text);
        } else {
            for (JQuickHtmlNode child : children) {
                out.append(child == null ? "" : child.toString());
            }
        }
        out.append("</").append(name).append('>');
        return out.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
