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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;

import java.util.*;

/**
 * 样式属性注册表。仅保留清单中会被 PDF 渲染消费的 76 个键。
 */
public final class JQuickBIAstStyleRegistry {

    private static final Map<String, JQuickBIAstStyleProperty> PROPERTIES = new LinkedHashMap<String, JQuickBIAstStyleProperty>();

    static {
        String size = "尺寸盒模型";
        add("width", "width", size, -1, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("height", "height", size, -1, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("minWidth", "min-width", size, -1, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("maxWidth", "max-width", size, -1, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("minHeight", "min-height", size, -1, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("maxHeight", "max-height", size, -1, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("padding", "padding", size, 0, JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.FREE);
        add("paddings", "paddings", size, 0, JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.FREE);
        add("commonPadding", "commonPadding", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("paddingTop", "padding-top", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("paddingRight", "padding-right", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("paddingBottom", "padding-bottom", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("paddingLeft", "padding-left", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("margin", "margin", size, 0, JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.FREE);
        add("margins", "margins", size, 0, JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.FREE);
        add("commonMargin", "commonMargin", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("marginTop", "margin-top", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("marginRight", "margin-right", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("marginBottom", "margin-bottom", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("marginLeft", "margin-left", size, 0, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("relativePosition", "relative-position", size, 0, JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.FREE);
        add("angleInRadians", "angle-in-radians", size, 0, JQuickBIAstValueRules.NUMBER, JQuickFeatureTier.FREE);

        String font = "文本字体";
        add("font", "font", font, "HELVETICA", JQuickBIAstValueRules.FONT, JQuickFeatureTier.FREE);
        add("fontFamilyNames", "font-family-names", font, "", JQuickBIAstValueRules.TEXT, JQuickFeatureTier.FREE);
        add("fontColor", "font-color", font, "black", JQuickBIAstValueRules.COLOR, JQuickFeatureTier.FREE);
        add("color", "color", font, "black", JQuickBIAstValueRules.COLOR, JQuickFeatureTier.FREE);
        add("fontSize", "font-size", font, 12, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("fontWeight", "font-weight", font, "normal", JQuickBIAstValueRules.FONT_WEIGHT, JQuickFeatureTier.FREE);
        add("lineHeight", "line-height", font, null, JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("fontKerning", "font-kerning", font, null, JQuickBIAstValueRules.FONT_KERNING, JQuickFeatureTier.FREE);
        add("fontScript", "font-script", font, "common", JQuickBIAstValueRules.FONT_SCRIPT, JQuickFeatureTier.FREE);
        add("textAlign", "text-align", font, "left", JQuickBIAstValueRules.TEXT_ALIGN, JQuickFeatureTier.FREE);
        add("textAlignment", "text-alignment", font, "left", JQuickBIAstValueRules.TEXT_ALIGN, JQuickFeatureTier.FREE);
        add("verticalAlign", "vertical-align", font, null, JQuickBIAstValueRules.VERTICAL_ALIGN, JQuickFeatureTier.FREE);
        add("verticalAlignment", "vertical-alignment", font, null, JQuickBIAstValueRules.VERTICAL_ALIGN, JQuickFeatureTier.FREE);
        add("characterSpacing", "character-spacing", font, 0, JQuickBIAstValueRules.NUMBER, JQuickFeatureTier.FREE);
        add("splitCharacters", "split-characters", font, 0, JQuickBIAstValueRules.NUMBER, JQuickFeatureTier.FREE);
        add("wordSpacing", "word-spacing", font, 0, JQuickBIAstValueRules.NUMBER, JQuickFeatureTier.FREE);
        add("spacingRatio", "spacing-ratio", font, 0, JQuickBIAstValueRules.NUMBER, JQuickFeatureTier.FREE);
        add("textRenderingMode", "text-rendering-mode", font, 0, JQuickBIAstValueRules.intRange("整数 0~7", 0, 7), JQuickFeatureTier.FREE);
        add("baseDirection", "base-direction", font, null, JQuickBIAstValueRules.BASE_DIRECTION, JQuickFeatureTier.FREE);
        add("bold", "bold", font, false, JQuickBIAstValueRules.BOOLEAN, JQuickFeatureTier.FREE);
        add("italic", "italic", font, false, JQuickBIAstValueRules.BOOLEAN, JQuickFeatureTier.FREE);
        add("underline", "underline", font, false, JQuickBIAstValueRules.BOOLEAN, JQuickFeatureTier.FREE);
        add("lineThrough", "line-through", font, false, JQuickBIAstValueRules.BOOLEAN, JQuickFeatureTier.FREE);
        add("keepTogether", "keep-together", font, false, JQuickBIAstValueRules.BOOLEAN, JQuickFeatureTier.FREE);
        add("keepWithNext", "keep-with-next", font, false, JQuickBIAstValueRules.BOOLEAN, JQuickFeatureTier.FREE);

        String decoration = "背景边框阴影";
        add("background", "background", decoration, null, JQuickBIAstValueRules.COLOR, JQuickFeatureTier.FREE);
        add("backgroundColor", "background-color", decoration, null,
                JQuickBIAstValueRules.COLOR, JQuickFeatureTier.FREE);
        add("backgroundImage", "background-image", decoration, null,
                JQuickBIAstValueRules.NON_EMPTY_TEXT, JQuickFeatureTier.PAID);
        add("border", "border", decoration, null,
                JQuickBIAstValueRules.BORDER_SHORTHAND, JQuickFeatureTier.FREE);
        add("borderTop", "border-top", decoration, null,
                JQuickBIAstValueRules.BORDER_SHORTHAND, JQuickFeatureTier.FREE);
        add("borderRight", "border-right", decoration, null,
                JQuickBIAstValueRules.BORDER_SHORTHAND, JQuickFeatureTier.FREE);
        add("borderBottom", "border-bottom", decoration, null,
                JQuickBIAstValueRules.BORDER_SHORTHAND, JQuickFeatureTier.FREE);
        add("borderLeft", "border-left", decoration, null,
                JQuickBIAstValueRules.BORDER_SHORTHAND, JQuickFeatureTier.FREE);
        add("borderColor", "border-color", decoration, null,
                JQuickBIAstValueRules.MULTI_COLOR, JQuickFeatureTier.FREE);
        add("borderWidth", "border-width", decoration, null,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.FREE);
        add("borderStyle", "border-style", decoration, "solid",
                JQuickBIAstValueRules.BORDER_STYLE, JQuickFeatureTier.FREE);
        add("borderRadius", "border-radius", decoration, 0,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.PAID);
        add("radius", "radius", decoration, 0,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.PAID);
        add("borderTopLeftRadius", "border-top-left-radius", decoration, 0,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.PAID);
        add("borderTopRightRadius", "border-top-right-radius", decoration, 0,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.PAID);
        add("borderBottomRightRadius", "border-bottom-right-radius", decoration, 0,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.PAID);
        add("borderBottomLeftRadius", "border-bottom-left-radius", decoration, 0,
                JQuickBIAstValueRules.MULTI_LENGTH, JQuickFeatureTier.PAID);
        add("boxShadow", "box-shadow", decoration, null,
                JQuickBIAstValueRules.BOX_SHADOW, JQuickFeatureTier.PAID);
        add("strokeColor", "stroke-color", decoration, "black",
                JQuickBIAstValueRules.COLOR, JQuickFeatureTier.FREE);
        add("strokeWidth", "stroke-width", decoration, 1,
                JQuickBIAstValueRules.LENGTH, JQuickFeatureTier.FREE);
        add("opacity", "opacity", decoration, 1,
                JQuickBIAstValueRules.doubleRange("0~1", 0, 1), JQuickFeatureTier.FREE);

        String layout = "布局分页列表";
        add("display", "display", layout, null,
                JQuickBIAstValueRules.DISPLAY, JQuickFeatureTier.PAID);
        add("flexDirection", "flex-direction", layout, "row",
                JQuickBIAstValueRules.FLEX_DIRECTION, JQuickFeatureTier.PAID);
        add("flexWrap", "flex-wrap", layout, "nowrap",
                JQuickBIAstValueRules.FLEX_WRAP, JQuickFeatureTier.PAID);
        add("justifyContent", "justify-content", layout, "flex-start",
                JQuickBIAstValueRules.JUSTIFY_CONTENT, JQuickFeatureTier.PAID);
        add("alignItems", "align-items", layout, null,
                JQuickBIAstValueRules.VERTICAL_ALIGN, JQuickFeatureTier.PAID);
        add("listStyleType", "list-style-type", layout, "disc",
                JQuickBIAstValueRules.LIST_STYLE_TYPE, JQuickFeatureTier.FREE);
        add("pageSize", "page-size", layout, null,
                JQuickBIAstValueRules.NON_EMPTY_TEXT, JQuickFeatureTier.PROFESSIONAL);
        add("destination", "destination", layout, null,
                JQuickBIAstValueRules.NON_EMPTY_TEXT, JQuickFeatureTier.PROFESSIONAL);
    }

    private JQuickBIAstStyleRegistry() {
    }

    private static void add(String name, String cssName, String category, Object defaultValue, JQuickBIAstValueRule rule, JQuickFeatureTier tier) {
        PROPERTIES.put(name, new JQuickBIAstStyleProperty(name, cssName, category, defaultValue, rule, tier));
    }

    /**
     * 返回属性定义
     */
    public static JQuickBIAstStyleProperty get(String name) {
        if (name == null) {
            return null;
        }
        return PROPERTIES.get(normalize(name));
    }

    /**
     * 返回全部属性名，顺序与清单一致
     */
    public static List<String> names() {
        return Collections.unmodifiableList(new ArrayList<String>(PROPERTIES.keySet()));
    }

    /**
     * 返回全部样式属性
     */
    public static Set<JQuickBIAstStyleProperty> all() {
        return Collections.unmodifiableSet(new LinkedHashSet<JQuickBIAstStyleProperty>(PROPERTIES.values()));
    }

    /**
     * 归一化属性名，驼峰与短横线写法等价
     */
    public static String normalize(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "样式属性名不能为空");
        }
        String raw = name.trim();
        if (PROPERTIES.containsKey(raw)) {
            return raw;
        }
        StringBuilder out = new StringBuilder();
        boolean upper = false;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '-') {
                upper = true;
            } else if (upper) {
                out.append(Character.toUpperCase(ch));
                upper = false;
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    /**
     * 校验样式取值
     */
    public static String validate(String name, Object value) {
        String normalized = normalize(name);
        JQuickBIAstStyleProperty property = PROPERTIES.get(normalized);
        if (property == null) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_ATTRIBUTE_REJECTED, "不支持的样式属性: " + name);
        }
        if (value == null) {
            return normalized;
        }
        if (!property.getRule().matches(value)) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_ATTRIBUTE_REJECTED, "样式取值不合法: " + normalized + "，允许 " + property.getRule().description());
        }
        return normalized;
    }

    /**
     * 返回属性值文本，布尔值按 true / yes 输出为 true
     */
    public static String valueText(Object value) {
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue() ? "true" : "false";
        }
        return String.valueOf(value);
    }
}
