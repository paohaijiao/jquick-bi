/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/ast/node 包级业务测试。 */
class NodePackageTest {

    /**
     * 校验文本节点转义 HTML 并克隆取值。
     */
    @Test
    void textNodeEscapesHtmlAndClonesValue() {
        JQuickBIAstText text = new JQuickBIAstText("<b>x</b>");
        assertEquals("#text", text.getNodeName());
        assertTrue(text.toString().contains("&lt;b&gt;x&lt;/b&gt;"));
        assertEquals("<b>x</b>", text.clone().toString().replace("&lt;", "<").replace("&gt;", ">"));
        text.setText(null);
        assertEquals("", text.getText());
    }
}
