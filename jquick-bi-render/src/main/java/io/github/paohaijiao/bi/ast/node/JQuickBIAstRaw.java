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
 * 受信任的原始内容节点。仅用于调用方明确标记为可信的脚本或样式片段。
 */
@Data
public class JQuickBIAstRaw extends JQuickBIAstNode {

    private String html;

    /**
     * 构造原始内容节点
     */
    public JQuickBIAstRaw(String html) {
        this.html = html == null ? "" : html;
    }

    /**
     * 设置原始内容
     */
    public void setHtml(String html) {
        this.html = html == null ? "" : html;
    }

    @Override
    public String getNodeName() {
        return "#raw";
    }

    @Override
    public JQuickBIAstNode clone() {
        return new JQuickBIAstRaw(html);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }
}
