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
package io.github.paohaijiao.bi.ast.node;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickHtmlDocument;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * HTML 页面节点。输出 DOCTYPE、html 根、head 与 body，主体内容由调用方挂载。
 */
@Data
public class JQuickBIAstHtmlDocument extends JQuickBIAstNode implements JQuickHtmlDocument {

    private final List<JQuickHtmlNode> bodyNodes = new ArrayList<JQuickHtmlNode>();

    private final List<String> sourceEntries = new ArrayList<String>();

    private String title = "";

    @Override
    public String getNodeName() {
        return "#document";
    }

    @Override
    public void setTitle(String title) {
        this.title = title == null ? "" : title;
    }

    @Override
    public void addBodyNode(JQuickHtmlNode node) {
        if (node == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "主体节点不能为 null");
        }
        bodyNodes.add(node);
    }

    @Override
    public void addSourceEntry(String url) {
        if (url == null || url.trim().isEmpty()) {
            return;
        }
        sourceEntries.add(url);
    }

    /**
     * 返回主体节点不可修改视图
     */
    public List<JQuickHtmlNode> getBodyNodes() {
        return Collections.unmodifiableList(bodyNodes);
    }

    /**
     * 返回源码入口不可修改视图
     */
    public List<String> getSourceEntries() {
        return Collections.unmodifiableList(sourceEntries);
    }

    @Override
    public JQuickBIAstNode clone() {
        JQuickBIAstHtmlDocument copy = new JQuickBIAstHtmlDocument();
        copy.title = title;
        copy.bodyNodes.addAll(bodyNodes);
        copy.sourceEntries.addAll(sourceEntries);
        return copy;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }
}
