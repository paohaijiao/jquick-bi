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

import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 取值范围汇总。规则来源为元素清单、样式属性清单与取值规则表。
 */
public final class JQuickBIAstValueRules {

    public static final JQuickBIAstValueRule BOOLEAN = rule("true / yes / false / no", JQuickBIAstValueRules::isBoolean);

    public static final JQuickBIAstValueRule BORDER_STYLE = enumeration("solid / dashed / dotted / none / hidden / double / groove / ridge / inset / outset", "solid", "dashed", "dotted", "none", "hidden", "double", "groove", "ridge", "inset", "outset");

    public static final JQuickBIAstValueRule POSITIVE_INTEGER = rule(
            "正整数", value -> {
                try {
                    return Integer.parseInt(text(value)) > 0;
                } catch (NumberFormatException failure) {
                    return false;
                }
            });
    public static final JQuickBIAstValueRule NON_EMPTY_TEXT = rule(
            "非空文本", value -> !text(value).trim().isEmpty());
    public static final JQuickBIAstValueRule TEXT = rule(
            "文本", value -> true);
    public static final JQuickBIAstValueRule TEXT_ALIGN = enumeration(
            "left / center / right / justify", "left", "center", "right", "justify");
    public static final JQuickBIAstValueRule VERTICAL_ALIGN = enumeration(
            "top / middle / bottom / center", "top", "middle", "bottom", "center");
    public static final JQuickBIAstValueRule FONT_WEIGHT = enumeration(
            "bold / normal", "bold", "normal");
    public static final JQuickBIAstValueRule FONT_KERNING = enumeration(
            "yes / no", "yes", "no");
    public static final JQuickBIAstValueRule BASE_DIRECTION = enumeration(
            "rtl / ltr", "rtl", "ltr");
    public static final JQuickBIAstValueRule DISPLAY = enumeration(
            "flex / inline-flex", "flex", "inline-flex");
    public static final JQuickBIAstValueRule FLEX_DIRECTION = enumeration(
            "row / row-reverse / column / column-reverse",
            "row", "row-reverse", "column", "column-reverse");
    public static final JQuickBIAstValueRule FLEX_WRAP = enumeration(
            "nowrap / wrap / wrap-reverse", "nowrap", "wrap", "wrap-reverse");
    public static final JQuickBIAstValueRule JUSTIFY_CONTENT = enumeration(
            "flex-start / flex-end / start / end / left / right / center / space-between / space-around",
            "flex-start", "flex-end", "start", "end", "left", "right", "center",
            "space-between", "space-around");
    public static final JQuickBIAstValueRule LIST_STYLE_TYPE = enumeration(
            "disc / none", "disc", "none");
    public static final JQuickBIAstValueRule PAGE_BREAK = enumeration(
            "next_area / next_page / last_page", "next_area", "next_page", "last_page");
    public static final JQuickBIAstValueRule LIST_TYPE = enumeration(
            "ordered / unordered / ol / ul / number", "ordered", "unordered", "ol", "ul", "number");
    private static final Pattern LENGTH_PATTERN =
            Pattern.compile("^(?:auto|-?\\d+(?:\\.\\d+)?(?:px|pt|mm|cm|in|%)?)$");
    public static final JQuickBIAstValueRule LENGTH = rule(
            "px / pt / mm / cm / in / % / 无单位数字 / -1 / auto", JQuickBIAstValueRules::isLength);
    public static final JQuickBIAstValueRule MULTI_LENGTH = rule(
            "1~4 个长度值", JQuickBIAstValueRules::isMultiLength);
    private static final Pattern NUMBER_PATTERN =
            Pattern.compile("^-?\\d+(?:\\.\\d+)?$");
    public static final JQuickBIAstValueRule NUMBER = rule(
            "数值", value -> NUMBER_PATTERN.matcher(text(value)).matches());
    private static final Pattern HEX_COLOR_PATTERN =
            Pattern.compile("^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6})$");
    private static final Pattern COLOR_TOKEN_PATTERN =
            Pattern.compile("(#[0-9a-fA-F]{3,6}|[A-Za-z_]+|rgba?\\([^)]*\\)|linear-gradient\\([^)]*\\)|radial-gradient\\([^)]*\\))");
    private static final Set<String> COLOR_NAMES = new HashSet<String>(Arrays.asList(
            "black", "white", "red", "green", "lime", "blue", "yellow", "cyan", "aqua",
            "magenta", "fuchsia", "gray", "grey", "darkgray", "lightgray", "orange",
            "pink", "purple", "brown", "maroon", "olive", "navy", "teal", "silver"));
    public static final JQuickBIAstValueRule MULTI_COLOR = rule(
            "1~4 个颜色值", JQuickBIAstValueRules::isMultiColor);
    public static final JQuickBIAstValueRule COLOR = rule(
            "#RGB / #RRGGBB / rgb() / rgba() / 颜色名 / linear-gradient() / radial-gradient()",
            JQuickBIAstValueRules::isColor);
    public static final JQuickBIAstValueRule BORDER_SHORTHAND = rule(
            "线宽 线型 颜色，顺序任意", JQuickBIAstValueRules::isBorderShorthand);
    public static final JQuickBIAstValueRule BOX_SHADOW = rule(
            "x y [blur] [spread] 颜色，可 inset 或多组逗号分隔", JQuickBIAstValueRules::isBoxShadow);
    private static final Set<String> FONT_NAMES = new HashSet<String>(Arrays.asList(
            "HELVETICA", "HELVETICA_BOLD", "HELVETICA_OBLIQUE", "HELVETICA_BOLD_OBLIQUE",
            "COURIER", "COURIER_BOLD", "COURIER_OBLIQUE", "COURIER_BOLD_OBLIQUE",
            "TIMES_ROMAN", "TIMES_BOLD", "TIMES_ITALIC", "TIMES_BOLD_ITALIC",
            "SYMBOL", "ZAPF_DINGBATS"));
    public static final JQuickBIAstValueRule FONT = rule(
            "14 种标准 PDF 字体名", value -> FONT_NAMES.contains(text(value).toUpperCase(Locale.ROOT)));
    private static final Set<String> FONT_SCRIPTS = new HashSet<String>(Arrays.asList(
            "common", "latin", "arabic", "right_to_left_arabic", "hebrew", "cyrillic",
            "greek", "han", "hiragana", "katakana", "thai", "devanagari"));
    public static final JQuickBIAstValueRule FONT_SCRIPT = rule(
            "common / latin / right_to_left_arabic 等 UnicodeScript 代码",
            value -> FONT_SCRIPTS.contains(text(value).toLowerCase(Locale.ROOT)));

    private JQuickBIAstValueRules() {
    }

    /**
     * 创建枚举规则
     */
    public static JQuickBIAstValueRule enumeration(String description, final String... values) {
        final Set<String> allowed = new HashSet<String>(Arrays.asList(values));
        return rule(description, value -> allowed.contains(text(value).toLowerCase(Locale.ROOT)));
    }

    /**
     * 创建整数范围规则
     */
    public static JQuickBIAstValueRule intRange(String description, final int min, final int max) {
        return rule(description, value -> {
            try {
                int number = Integer.parseInt(text(value));
                return number >= min && number <= max;
            } catch (NumberFormatException failure) {
                return false;
            }
        });
    }

    /**
     * 创建数值范围规则
     */
    public static JQuickBIAstValueRule doubleRange(String description, final double min, final double max) {
        return rule(description, value -> {
            try {
                double number = Double.parseDouble(text(value));
                return number >= min && number <= max;
            } catch (NumberFormatException failure) {
                return false;
            }
        });
    }

    /**
     * 判断是否为长度值
     */
    public static boolean isLength(Object value) {
        return value != null && LENGTH_PATTERN.matcher(text(value)).matches();
    }

    /**
     * 判断是否为颜色值
     */
    public static boolean isColor(Object value) {
        if (value == null) {
            return false;
        }
        String raw = text(value).trim();
        if (HEX_COLOR_PATTERN.matcher(raw).matches()) {
            return true;
        }
        if (COLOR_NAMES.contains(raw.toLowerCase(Locale.ROOT).replace("_", ""))) {
            return true;
        }
        if (raw.startsWith("rgb(") || raw.startsWith("rgba(")) {
            return isRgbColor(raw);
        }
        return (raw.startsWith("linear-gradient(") || raw.startsWith("radial-gradient(")) && raw.endsWith(")") && raw.indexOf('(') < raw.lastIndexOf(')');
    }

    private static JQuickBIAstValueRule rule(String description, Predicate<Object> predicate) {
        return new JQuickBIAstValueRule() {
            @Override
            public boolean matches(Object value) {
                return value != null && predicate.test(value);
            }

            @Override
            public String description() {
                return description;
            }
        };
    }

    private static String text(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static boolean isBoolean(Object value) {
        String lower = text(value).toLowerCase(Locale.ROOT);
        return "true".equals(lower) || "yes".equals(lower) || "false".equals(lower) || "no".equals(lower);
    }

    private static boolean isMultiLength(Object value) {
        String[] parts = splitSpaces(text(value));
        if (parts.length < 1 || parts.length > 4) {
            return false;
        }
        for (String part : parts) {
            if (!isLength(part)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isMultiColor(Object value) {
        List<String> parts = splitTopLevel(text(value));
        if (parts.isEmpty() || parts.size() > 4) {
            return false;
        }
        for (String part : parts) {
            if (!isColor(part.trim())) {
                return false;
            }
        }
        return true;
    }

    private static boolean isRgbColor(String raw) {
        boolean alphaAllowed = raw.startsWith("rgba(");
        int open = raw.indexOf('(');
        int close = raw.lastIndexOf(')');
        if (open < 0 || close <= open) {
            return false;
        }
        String[] parts = raw.substring(open + 1, close).split(",");
        if (parts.length != (alphaAllowed ? 4 : 3)) {
            return false;
        }
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (i == 3) {
                try {
                    double alpha = Double.parseDouble(part);
                    if (alpha < 0 || alpha > 1) {
                        return false;
                    }
                } catch (NumberFormatException failure) {
                    return false;
                }
            } else if (!part.matches("^\\d+(?:\\.\\d+)?%?$")) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBorderShorthand(Object value) {
        String[] parts = splitSpaces(text(value));
        if (parts.length < 1 || parts.length > 3) {
            return false;
        }
        for (String part : parts) {
            if (!isLength(part) && !isColor(part)
                    && !BORDER_STYLE.matches(part)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBoxShadow(Object value) {
        String raw = text(value).trim();
        if (raw.isEmpty()) {
            return false;
        }
        List<String> groups = splitTopLevel(raw);
        if (groups.isEmpty()) {
            return false;
        }
        for (String group : groups) {
            String body = group.trim();
            if (body.startsWith("inset ")) {
                body = body.substring(6).trim();
            }
            String color = findColor(body);
            if (color == null) {
                return false;
            }
            String rest = body.replace(color, " ").trim();
            String[] tokens = splitSpaces(rest);
            int lengths = 0;
            for (String token : tokens) {
                if (isLength(token)) {
                    lengths++;
                } else {
                    return false;
                }
            }
            if (lengths < 2 || lengths > 4) {
                return false;
            }
        }
        return true;
    }

    private static String findColor(String value) {
        Matcher matcher = COLOR_TOKEN_PATTERN.matcher(value);
        while (matcher.find()) {
            String token = matcher.group();
            if (isColor(token)) {
                return token;
            }
        }
        return null;
    }

    private static List<String> splitTopLevel(String value) {
        List<String> result = new ArrayList<String>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth = Math.max(0, depth - 1);
            } else if (ch == ',' && depth == 0) {
                result.add(value.substring(start, i));
                start = i + 1;
            }
        }
        result.add(value.substring(start));
        return result;
    }

    private static String[] splitSpaces(String value) {
        return value.trim().split("\\s+");
    }
}
