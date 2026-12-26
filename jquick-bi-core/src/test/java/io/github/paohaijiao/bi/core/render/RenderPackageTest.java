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

package io.github.paohaijiao.bi.core.render;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/core/render 包的业务语义测试。
 */
class RenderPackageTest {

    /**
     * 校验属性定义要求非空白的属性名。
     */
    @Test
    void attributeDefinitionRequiresNonBlankName() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickAttributeDefinition(null, "string"))
                        .getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickAttributeDefinition("  ", "string"))
                        .getErrorCode());
        JQuickAttributeDefinition attribute = new JQuickAttributeDefinition("title", "string");
        assertEquals("title", attribute.getName());
        assertEquals("string", attribute.getType());
        assertEquals(JQuickEscapeStrategy.HTML_ATTRIBUTE, attribute.getEscapeStrategy());
    }

    /**
     * 校验属性定义拒绝 null 转义策略。
     */
    @Test
    void attributeDefinitionRejectsNullEscapeStrategy() {
        JQuickAttributeDefinition attribute = new JQuickAttributeDefinition("href", "url");
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> attribute.setEscapeStrategy(null))
                        .getErrorCode());

        attribute.setEscapeStrategy(JQuickEscapeStrategy.URL);
        assertEquals(JQuickEscapeStrategy.URL, attribute.getEscapeStrategy());
        attribute.setBooleanAttribute(true);
        assertTrue(attribute.isBooleanAttribute());
    }

    /**
     * 校验转义策略枚举完整暴露四种策略。
     */
    @Test
    void escapeStrategyExposesAllFourPolicies() {
        assertArrayEquals(new JQuickEscapeStrategy[]{
                JQuickEscapeStrategy.NONE,
                JQuickEscapeStrategy.HTML_TEXT,
                JQuickEscapeStrategy.HTML_ATTRIBUTE,
                JQuickEscapeStrategy.URL
        }, JQuickEscapeStrategy.values());
    }

    /**
     * 校验样式声明按插入顺序将驼峰属性名转为短横线 CSS 文本。
     */
    @Test
    void styleDeclarationSerializesCamelCaseToKebabCaseInInsertionOrder() {
        JQuickStyleDeclaration style = new JQuickStyleDeclaration();
        style.set("backgroundColor", "#fff");
        style.set("fontSize", 14);
        style.set("ignored", null);

        assertEquals("background-color:#fff;font-size:14", style.toCssText());
        assertEquals("#fff", style.get("backgroundColor"));
        assertTrue(style.contains("fontSize"));
        assertTrue(style.contains("ignored"));
        assertNull(style.get("ignored"));
        assertEquals(Integer.valueOf(14), style.remove("fontSize"));
        assertFalse(style.contains("fontSize"));
    }

    /**
     * 校验样式声明拒绝 null 属性表与空白属性名。
     */
    @Test
    void styleDeclarationRejectsNullPropertiesAndBlankKey() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> new JQuickStyleDeclaration(null))
                        .getErrorCode());

        JQuickStyleDeclaration style = new JQuickStyleDeclaration();
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> style.set(" ", "1px"))
                        .getErrorCode());
        assertTrue(style.isEmpty());
    }

    /**
     * 校验样式声明防御性拷贝属性表并暴露只读视图。
     */
    @Test
    void styleDeclarationDefensivelyCopiesAndExposesReadOnlyView() {
        Map<String, Object> source = new LinkedHashMap<String, Object>();
        source.put("color", "red");
        JQuickStyleDeclaration style = new JQuickStyleDeclaration(source);
        source.put("color", "blue");
        assertEquals("red", style.get("color"));
        assertEquals("color:red", style.toCssText());
        assertThrows(UnsupportedOperationException.class, () -> style.getProperties().put("border", "1px"));
    }

    /**
     * 校验 HTML 节点渲染不修改自身状态。
     */
    @Test
    void htmlNodeRendersWithoutMutatingState() {
        JQuickHtmlNode node = new JQuickHtmlNode() {
            @Override
            public String getNodeName() {
                return "span";
            }

            @Override
            public void render(StringBuilder out) {
                out.append("<span>abi</span>");
            }

            @Override
            public String toString() {
                StringBuilder out = new StringBuilder();
                render(out);
                return out.toString();
            }
        };

        assertEquals("span", node.getNodeName());
        assertEquals("<span>abi</span>", node.toString());
        StringBuilder first = new StringBuilder();
        StringBuilder second = new StringBuilder();
        node.render(first);
        node.render(second);
        assertEquals(first.toString(), second.toString());
    }

    /**
     * 校验 HTML 文档装配标题、主体与源码入口。
     */
    @Test
    void htmlDocumentAssemblesTitleBodyAndSourceEntry() {
        final StringBuilder buffer = new StringBuilder();
        JQuickHtmlDocument document = new JQuickHtmlDocument() {
            @Override
            public void setTitle(String title) {
                buffer.append("<title>").append(title).append("</title>");
            }

            @Override
            public void addBodyNode(JQuickHtmlNode node) {
                node.render(buffer);
            }

            @Override
            public void addSourceEntry(String url) {
                buffer.append("<script src=\"").append(url).append("\"></script>");
            }

            @Override
            public String getNodeName() {
                return "html";
            }

            @Override
            public void render(StringBuilder out) {
                out.append(buffer);
            }

            @Override
            public String toString() {
                return buffer.toString();
            }
        };

        document.setTitle("销售看板");
        document.addBodyNode(new JQuickHtmlNode() {
            @Override
            public String getNodeName() {
                return "div";
            }

            @Override
            public void render(StringBuilder out) {
                out.append("<div>总计</div>");
            }

            @Override
            public String toString() {
                return "<div>总计</div>";
            }
        });
        document.addSourceEntry("/source.js");

        assertEquals("html", document.getNodeName());
        assertTrue(buffer.toString().contains("<title>销售看板</title>"));
        assertTrue(buffer.toString().contains("<div>总计</div>"));
        assertTrue(buffer.toString().contains("<script src=\"/source.js\"></script>"));
    }

    /**
     * 校验组件可读取类型标识。
     */
    @Test
    void componentExposesTypeIdentifier() {
        JQuickComponent component = new JQuickComponent() {
            @Override
            public String getComponentType() {
                return "bar-chart";
            }
        };
        assertEquals("bar-chart", component.getComponentType());
    }
}
