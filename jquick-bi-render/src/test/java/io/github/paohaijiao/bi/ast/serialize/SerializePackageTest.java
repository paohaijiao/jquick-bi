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

package io.github.paohaijiao.bi.ast.serialize;

import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstText;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/ast/serialize 包级业务测试：HTML 输出模式、转义与序列化校验。 */
class SerializePackageTest {

    /**
     * 校验 HTML 输出模式枚举覆盖 HTML5 与 XHTML。
     */
    @Test
    void htmlModeCoversHtml5AndXhtml() {
        assertArrayEquals(new JQuickBIAstHtmlMode[]{
                JQuickBIAstHtmlMode.HTML5, JQuickBIAstHtmlMode.XHTML
        }, JQuickBIAstHtmlMode.values());
    }

    /**
     * 校验 AST 序列化器转义文本、支持格式化输出并拒绝 null 节点。
     */
    @Test
    void serializerEscapesTextAndRejectsNullNode() {
        JQuickBIAstElement div = JQuickBIAstElement.create("div");
        div.setAttribute("class", "panel");
        div.appendChild(new JQuickBIAstText("<b>x</b>"));

        String html = JQuickBIAstSerializer.render(div, null,
                JQuickBIAstSerializerConfig.defaultConfig());
        assertEquals("<div class=\"panel\">&lt;b&gt;x&lt;/b&gt;</div>", html);

        JQuickBIAstElement outer = JQuickBIAstElement.create("div");
        outer.appendChild(div);
        String pretty = JQuickBIAstSerializer.toPrettyString(outer, null, null);
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("&lt;b&gt;x&lt;/b&gt;"));

        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> JQuickBIAstSerializer.render(null))
                        .getErrorCode());
    }
}
