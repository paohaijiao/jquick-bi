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
 * 文本节点。输出时执行 HTML 文本转义。
 */
@Data
public class JQuickBIAstText extends JQuickBIAstNode {

    private String text;

    /**
     * 构造文本节点
     */
    public JQuickBIAstText(String text) {
        this.text = text == null ? "" : text;
    }

    /**
     * 设置文本内容
     */
    public void setText(String text) {
        this.text = text == null ? "" : text;
    }

    @Override
    public String getNodeName() {
        return "#text";
    }

    @Override
    public JQuickBIAstNode clone() {
        return new JQuickBIAstText(text);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }
}
