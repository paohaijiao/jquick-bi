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
package io.github.paohaijiao.bi.visual.theme;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 内置主题与主题引用解析。
 */
public final class JQuickBIThemeRegistry {

    public static final String LIGHT = "light";

    public static final String DARK = "dark";

    private static final Map<String, JQuickBITheme> BUILT_IN = new LinkedHashMap<String, JQuickBITheme>();

    static {
        JQuickBITheme light = new JQuickBITheme(LIGHT, "浅色主题");
        light.setPalette(Arrays.asList("#2563eb", "#16a34a", "#f59e0b", "#dc2626", "#7c3aed"));
        light.setBackground("#ffffff");
        light.setTextColor("#1f2937");
        light.setGridColor("#e5e7eb");
        BUILT_IN.put(LIGHT, light);

        JQuickBITheme dark = new JQuickBITheme(DARK, "深色主题");
        dark.setPalette(Arrays.asList("#60a5fa", "#34d399", "#fbbf24", "#f87171", "#a78bfa"));
        dark.setBackground("#111827");
        dark.setTextColor("#e5e7eb");
        dark.setGridColor("#374151");
        BUILT_IN.put(DARK, dark);
    }

    private JQuickBIThemeRegistry() {
    }

    /**
     * 返回内置主题。
     */
    public static JQuickBITheme builtIn(String id) {
        String key = id == null || id.trim().isEmpty() ? LIGHT : id.toLowerCase(Locale.ROOT);
        JQuickBITheme theme = BUILT_IN.get(key);
        if (theme == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "主题不存在: " + id);
        }
        return copy(theme);
    }

    /**
     * 返回支持的主题标识清单。
     */
    public static List<String> supported() {
        return Collections.unmodifiableList(new ArrayList<String>(BUILT_IN.keySet()));
    }

    /**
     * 按主题引用与选项解析主题。选项可以覆盖内置主题的部分属性。
     */
    public static JQuickBITheme resolve(String themeRef, Map<String, Object> options) {
        JQuickBITheme theme = builtIn(themeRef);
        if (options == null || options.isEmpty()) {
            return theme;
        }
        Object palette = options.get("palette");
        if (palette instanceof List) {
            List<String> colors = new ArrayList<String>();
            for (Object value : (List<?>) palette) {
                colors.add(String.valueOf(value));
            }
            if (!colors.isEmpty()) {
                theme.setPalette(colors);
            }
        }
        Object fontFamily = options.get("fontFamily");
        if (fontFamily != null) {
            theme.setFontFamily(String.valueOf(fontFamily));
        }
        Object fontSize = options.get("fontSize");
        if (fontSize instanceof Number) {
            theme.setFontSize(((Number) fontSize).intValue());
        }
        Object background = options.get("background");
        if (background != null) {
            theme.setBackground(String.valueOf(background));
        }
        Object gridColor = options.get("gridColor");
        if (gridColor != null) {
            theme.setGridColor(String.valueOf(gridColor));
        }
        Object textColor = options.get("textColor");
        if (textColor != null) {
            theme.setTextColor(String.valueOf(textColor));
        }
        Object riseRedFallGreen = options.get("riseRedFallGreen");
        if (riseRedFallGreen instanceof Boolean) {
            theme.setRiseRedFallGreen((Boolean) riseRedFallGreen);
        }
        return theme;
    }

    private static JQuickBITheme copy(JQuickBITheme source) {
        JQuickBITheme copy = new JQuickBITheme(source.getId(), source.getName());
        copy.setPalette(source.getPalette());
        copy.setFontFamily(source.getFontFamily());
        copy.setFontSize(source.getFontSize());
        copy.setBackground(source.getBackground());
        copy.setGridColor(source.getGridColor());
        copy.setTextColor(source.getTextColor());
        copy.setRiseRedFallGreen(source.isRiseRedFallGreen());
        return copy;
    }
}
