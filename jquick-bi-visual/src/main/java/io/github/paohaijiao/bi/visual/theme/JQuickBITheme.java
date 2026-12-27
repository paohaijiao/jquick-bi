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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;
/**
 * 图表主题。配色、字体、网格与背景由主题统一提供，不在这里做授权判断。
 */
@Data
public class JQuickBITheme {

    private String id;

    private String name;

    private List<String> palette = new ArrayList<String>();

    private String fontFamily = "sans-serif";

    private int fontSize = 12;

    private String gridColor = "#e5e7eb";

    private String background = "#ffffff";

    private String textColor = "#1f2937";

    private boolean riseRedFallGreen;

    public JQuickBITheme() {
    }

    public JQuickBITheme(String id, String name) {
        setId(id);
        this.name = name;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "主题标识不能为空");
        }
        this.id = id;
    }

    public List<String> getPalette() {
        return Collections.unmodifiableList(palette);
    }

    public void setPalette(List<String> palette) {
        if (palette == null || palette.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "主题配色不能为空");
        }
        this.palette = new ArrayList<String>(palette);
    }

    public void setFontFamily(String fontFamily) {
        if (fontFamily == null || fontFamily.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字体不能为空");
        }
        this.fontFamily = fontFamily;
    }

    public void setFontSize(int fontSize) {
        if (fontSize <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "字号必须大于 0");
        }
        this.fontSize = fontSize;
    }

    /**
     * 按序号返回配色，越界时循环取色。

     */
    public String color(int index) {
        int safe = index < 0 ? 0 : index;
        return palette.get(safe % palette.size());
    }

    /**
     * 返回主题属性的只读映射，供渲染选项合并。
     *
     * @return 主题属性
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("id", id);
        result.put("name", name);
        result.put("palette", getPalette());
        result.put("fontFamily", fontFamily);
        result.put("fontSize", fontSize);
        result.put("gridColor", gridColor);
        result.put("background", background);
        result.put("textColor", textColor);
        result.put("riseRedFallGreen", riseRedFallGreen);
        return result;
    }
}
