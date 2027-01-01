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
package io.github.paohaijiao.bi.ast;

import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementDefinition;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementRegistry;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstStyleRegistry;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 元素、样式与注册优先级测试。
 */
public class JQuickBIAstRegistryTest {

    @Test
    public void builtinListsFollowWorkbook() {
        // 工作表为 26 行（h1~h6 合并一行），展开后注册表为 31 个具体标签。
        String[] workbookRows = {"pdf", "body", "h1", "h2", "h3", "h4", "h5", "h6",
                "p", "span", "br", "tab", "div", "list", "li", "table", "tr", "th",
                "td", "image", "svg", "tree", "button", "checkbox", "comboBoxField",
                "textArea", "areaBreak", "htmlPageBreak", "lineSeparator", "template"};
        for (String tag : workbookRows) {
            assertNotNull(JQuickBIAstElementRegistry.lookup(tag), tag);
        }
        assertEquals(31, JQuickBIAstElementRegistry.allTags().size());
        assertEquals(30, JQuickBIAstElementRegistry.supported().size());
        assertEquals(76, JQuickBIAstStyleRegistry.names().size());
        assertFalse(JQuickBIAstElementRegistry.supported().contains("template"));
        assertNotNull(JQuickBIAstElementRegistry.lookup("template"));
        assertEquals(JQuickFeatureTier.PROFESSIONAL,
                JQuickBIAstElementRegistry.lookup("svg").getFeatureTier());
        assertEquals(JQuickFeatureTier.PAID,
                JQuickBIAstElementRegistry.lookup("checkbox").getFeatureTier());
    }

    @Test
    public void registrationUsesLowerPriorityValueAsWinner() {
        JQuickBIAstElementDefinition loose = JQuickBIAstElementDefinition.builder("customAst")
                .children(true).commonAttributes().build();
        JQuickBIAstElementDefinition strict = JQuickBIAstElementDefinition.builder("customAst")
                .children(false).build();
        JQuickBIAstElementRegistry.register(loose, 10);
        JQuickBIAstElementRegistry.register(strict, 5);
        assertFalse(JQuickBIAstElementRegistry.lookup("customAst").allowsChildren());
        JQuickBIAstElementDefinition ignored = JQuickBIAstElementDefinition.builder("customAst")
                .children(true).build();
        JQuickBIAstElementRegistry.register(ignored, 20);
        assertFalse(JQuickBIAstElementRegistry.lookup("customAst").allowsChildren());
    }

    @Test
    public void defaultsAreAppliedFromDefinition() {
        JQuickBIAstElement h1 = JQuickBIAstElement.create("h1");
        assertEquals("24pt", h1.getStyle("fontSize"));
        assertEquals("34", h1.getStyle("lineHeight"));
        assertEquals("bold", h1.getStyle("fontWeight"));
        assertTrue(h1.toString().contains("font-size:24pt"));
        assertEquals("", JQuickBIAstElement.create("image").getAttribute("alt"));
    }

    @Test
    public void styleNamesAndValuesAreValidated() {
        assertEquals("fontSize", JQuickBIAstStyleRegistry.normalize("font-size"));
        assertEquals("fontSize", JQuickBIAstStyleRegistry.validate("font-size", "12pt"));
        assertThrows(JQuickBIException.class,
                () -> JQuickBIAstStyleRegistry.validate("font-size", "huge"));
        assertThrows(JQuickBIException.class,
                () -> JQuickBIAstStyleRegistry.validate("unknownStyle", "1"));
    }

    @Test
    public void childAndTextRulesAreEnforced() {
        assertThrows(JQuickBIException.class,
                () -> JQuickBIAstElementRegistry.validateChild("p", "div"));
        JQuickBIAstElementRegistry.validateText("svg", "${name}");
        JQuickBIAstElementRegistry.validateText("svg", "&name");
        assertThrows(JQuickBIException.class,
                () -> JQuickBIAstElementRegistry.validateText("svg", "plain"));
        JQuickBIAstElementRegistry.validateText("htmlPageBreak", "next_page");
        assertThrows(JQuickBIException.class,
                () -> JQuickBIAstElementRegistry.validateText("htmlPageBreak", "other"));
    }

    @Test
    public void unsupportedElementIsRejected() {
        assertThrows(JQuickBIException.class, () -> JQuickBIAstElement.create("template"));
        assertThrows(JQuickBIException.class, () -> JQuickBIAstElement.create("script"));
    }

    @Test
    public void astNodeFactoryIsRegistered() {
        JQuickHtmlNodeFactory factory = JQuickSpiRegistry
                .highest(JQuickHtmlNodeFactory.class).orElse(null);
        assertNotNull(factory);
        assertEquals("jquick-bi-ast", factory.getId());
    }
}
