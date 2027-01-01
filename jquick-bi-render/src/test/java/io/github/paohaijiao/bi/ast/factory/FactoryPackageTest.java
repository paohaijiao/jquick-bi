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

package io.github.paohaijiao.bi.ast.factory;

import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/ast/factory 包级业务测试。 */
class FactoryPackageTest {

    /**
     * 校验文档工厂与节点工厂可创建可渲染的文档与节点。
     */
    @Test
    void factoriesCreateRenderableDocumentAndNodes() {
        JQuickBIAstDocumentFactory documentFactory = new JQuickBIAstDocumentFactory();
        assertEquals("jquick-bi-ast", documentFactory.getId());
        assertNotNull(documentFactory.create());

        JQuickBIAstNodeFactory nodeFactory = new JQuickBIAstNodeFactory();
        JQuickHtmlNode root = nodeFactory.createElement("div");
        nodeFactory.setAttribute(root, "class", "panel");
        nodeFactory.appendChild(root, nodeFactory.createText("内容"));
        assertTrue(root.toString().contains("panel"));
        assertTrue(root.toString().contains("内容"));
    }
}
