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
package io.github.paohaijiao.bi.ast.constraint;

import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;

/**
 * 元素清单的内置定义。每个静态类都是一个 SPI 实现，可按类全名单独注册或覆盖。
 */
public final class JQuickBIAstBuiltinElements {

    private JQuickBIAstBuiltinElements() {
    }

    private static JQuickBIAstElementDefinition.Builder block(String tag) {
        return JQuickBIAstElementDefinition.builder(tag)
                .children(true)
                .commonAttributes()
                .allStyles();
    }

    private static JQuickBIAstElementDefinition.Builder text(String tag) {
        return JQuickBIAstElementDefinition.builder(tag)
                .children(true)
                .commonAttributes()
                .allStyles();
    }

    private static JQuickBIAstElementDefinition.Builder cell(String tag) {
        return text(tag).attribute("colspan", "positiveInteger", JQuickBIAstValueRules.POSITIVE_INTEGER)
                .attribute("rowspan", "positiveInteger", JQuickBIAstValueRules.POSITIVE_INTEGER);
    }

    private abstract static class Base extends JQuickBIAstElementDefinition {

        protected Base(Builder builder) {
            super(builder);
        }
    }

    /**
     * pdf 文档根元素。
     */
    public static final class Pdf extends Base {
        public Pdf() {
            super(block("pdf").childTags("body"));
        }
    }

    /**
     * body 正文容器。
     */
    public static final class Body extends Base {
        public Body() {
            super(block("body"));
        }
    }

    /**
     * h1 标题。
     */
    public static final class H1 extends Base {
        public H1() {
            super(text("h1").defaultStyle("fontSize", "24pt")
                    .defaultStyle("lineHeight", "34").defaultStyle("fontWeight", "bold"));
        }
    }

    /**
     * h2 标题。
     */
    public static final class H2 extends Base {
        public H2() {
            super(text("h2").defaultStyle("fontSize", "20pt")
                    .defaultStyle("lineHeight", "30").defaultStyle("fontWeight", "bold"));
        }
    }

    /**
     * h3 标题。
     */
    public static final class H3 extends Base {
        public H3() {
            super(text("h3").defaultStyle("fontSize", "16pt")
                    .defaultStyle("lineHeight", "24").defaultStyle("fontWeight", "bold"));
        }
    }

    /**
     * h4 标题。
     */
    public static final class H4 extends Base {
        public H4() {
            super(text("h4").defaultStyle("fontSize", "14pt")
                    .defaultStyle("lineHeight", "22").defaultStyle("fontWeight", "bold"));
        }
    }

    /**
     * h5 标题。
     */
    public static final class H5 extends Base {
        public H5() {
            super(text("h5").defaultStyle("fontSize", "12pt")
                    .defaultStyle("lineHeight", "20").defaultStyle("fontWeight", "bold"));
        }
    }

    /**
     * h6 标题。
     */
    public static final class H6 extends Base {
        public H6() {
            super(text("h6").defaultStyle("fontSize", "10pt")
                    .defaultStyle("lineHeight", "18").defaultStyle("fontWeight", "bold"));
        }
    }

    /**
     * p 段落。
     */
    public static final class P extends Base {
        public P() {
            super(text("p").childTags("span", "tab", "br")
                    .defaultStyle("lineHeight", "20"));
        }
    }

    /**
     * span 行内片段。
     */
    public static final class Span extends Base {
        public Span() {
            super(text("span").childTags("span", "tab", "br"));
        }
    }

    /**
     * br 换行。
     */
    public static final class Br extends Base {
        public Br() {
            super(JQuickBIAstElementDefinition.builder("br")
                    .selfClosing(true).children(false));
        }
    }

    /**
     * tab 光标右移。
     */
    public static final class Tab extends Base {
        public Tab() {
            super(JQuickBIAstElementDefinition.builder("tab")
                    .children(false)
                    .attribute("width", "length", JQuickBIAstValueRules.LENGTH)
                    .styles("width"));
        }
    }

    /**
     * div 块容器。
     */
    public static final class Div extends Base {
        public Div() {
            super(block("div"));
        }
    }

    /**
     * list 列表容器。
     */
    public static final class List extends Base {
        public List() {
            super(block("list")
                    .childTags("li")
                    .attribute("listType", "enum", JQuickBIAstValueRules.LIST_TYPE));
        }
    }

    /**
     * li 列表项。
     */
    public static final class Li extends Base {
        public Li() {
            super(text("li"));
        }
    }

    /**
     * table 表格。
     */
    public static final class Table extends Base {
        public Table() {
            super(block("table").childTags("tr").defaultStyle("border", "0"));
        }
    }

    /**
     * tr 表格行。
     */
    public static final class Tr extends Base {
        public Tr() {
            super(block("tr").childTags("th", "td"));
        }
    }

    /**
     * th 表头单元格。
     */
    public static final class Th extends Base {
        public Th() {
            super(cell("th"));
        }
    }

    /**
     * td 数据单元格。
     */
    public static final class Td extends Base {
        public Td() {
            super(cell("td"));
        }
    }

    /**
     * image 位图资源。
     */
    public static final class Image extends Base {
        public Image() {
            super(JQuickBIAstElementDefinition.builder("image")
                    .children(false)
                    .commonAttributes()
                    .attribute("src", "string", JQuickBIAstValueRules.NON_EMPTY_TEXT)
                    .attribute("alt", "string", JQuickBIAstValueRules.TEXT)
                    .defaultAttribute("alt", "")
                    .allStyles());
        }
    }

    /**
     * svg 矢量图占位符。
     */
    public static final class Svg extends Base {
        public Svg() {
            super(JQuickBIAstElementDefinition.builder("svg")
                    .children(true)
                    .commonAttributes()
                    .styles("width")
                    .tier(JQuickFeatureTier.PROFESSIONAL)
                    .fallback("p"));
        }
    }

    /**
     * tree 树形结构占位符。
     */
    public static final class Tree extends Base {
        public Tree() {
            super(JQuickBIAstElementDefinition.builder("tree")
                    .children(true)
                    .commonAttributes()
                    .allStyles()
                    .tier(JQuickFeatureTier.PROFESSIONAL)
                    .fallback("p"));
        }
    }

    /**
     * button 表单按钮。
     */
    public static final class Button extends Base {
        public Button() {
            super(text("button"));
        }
    }

    /**
     * checkbox 复选框。
     */
    public static final class Checkbox extends Base {
        public Checkbox() {
            super(text("checkbox")
                    .booleanAttribute("checked")
                    .tier(JQuickFeatureTier.PAID)
                    .fallback("p"));
        }
    }

    /**
     * comboBoxField 下拉框。
     */
    public static final class ComboBoxField extends Base {
        public ComboBoxField() {
            super(text("comboBoxField")
                    .tier(JQuickFeatureTier.PAID)
                    .fallback("p"));
        }
    }

    /**
     * textArea 多行文本域。
     */
    public static final class TextArea extends Base {
        public TextArea() {
            super(text("textArea")
                    .tier(JQuickFeatureTier.PAID)
                    .fallback("p"));
        }
    }

    /**
     * areaBreak 区域换页。
     */
    public static final class AreaBreak extends Base {
        public AreaBreak() {
            super(JQuickBIAstElementDefinition.builder("areaBreak")
                    .children(true)
                    .commonAttributes()
                    .styles("pageSize")
                    .tier(JQuickFeatureTier.PROFESSIONAL)
                    .fallback("div"));
        }
    }

    /**
     * htmlPageBreak 分页标签。
     */
    public static final class HtmlPageBreak extends Base {
        public HtmlPageBreak() {
            super(JQuickBIAstElementDefinition.builder("htmlPageBreak")
                    .children(true)
                    .commonAttributes()
                    .tier(JQuickFeatureTier.PROFESSIONAL)
                    .fallback("div"));
        }
    }

    /**
     * lineSeparator 分隔线。
     */
    public static final class LineSeparator extends Base {
        public LineSeparator() {
            super(JQuickBIAstElementDefinition.builder("lineSeparator")
                    .children(false)
                    .commonAttributes()
                    .styles("strokeColor", "strokeWidth", "width")
                    .tier(JQuickFeatureTier.PROFESSIONAL)
                    .fallback("div"));
        }
    }

    /**
     * template 模板片段，清单标注为当前渲染不可用。
     */
    public static final class Template extends Base {
        public Template() {
            super(JQuickBIAstElementDefinition.builder("template")
                    .children(true)
                    .supported(false)
                    .tier(JQuickFeatureTier.ENTERPRISE));
        }
    }
}
