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

import lombok.Data;

/**
 * 注释节点。序列化时会移除破坏注释结构的字符序列。
 */
@Data
public class JQuickBIAstComment extends JQuickBIAstNode {

    private String content;

    /**
     * 构造注释节点
     */
    public JQuickBIAstComment(String content) {
        this.content = content == null ? "" : content;
    }

    /**
     * 设置注释内容
     */
    public void setContent(String content) {
        this.content = content == null ? "" : content;
    }

    @Override
    public String getNodeName() {
        return "#comment";
    }

    @Override
    public JQuickBIAstNode clone() {
        return new JQuickBIAstComment(content);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }
}
