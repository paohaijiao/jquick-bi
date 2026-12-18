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
package io.github.paohaijiao.bi.data.style;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 主题样式继承与元素覆盖解析。返回样式声明，不产生 HTML 或 CSS 片段。
 */
public class JQuickBIStyleResolver {

    private final Map<String, JQuickStyleDeclaration> themes = new LinkedHashMap<String, JQuickStyleDeclaration>();

    public void registerTheme(String themeId, Map<String, Object> properties) {
        if (themeId == null || themeId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "主题标识不能为空");
        }
        themes.put(themeId, new JQuickStyleDeclaration(properties));
    }

    /**
     * 按主题基础样式与元素覆盖样式解析最终样式。元素覆盖优先。
     *
     * @param canvas  画布
     * @param element 元素
     * @return 最终样式声明
     */
    public JQuickStyleDeclaration resolve(JQuickCanvas canvas, JQuickCanvasElement element) {
        if (canvas == null || element == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布与元素均不能为 null");
        }
        Map<String, Object> resolved = new LinkedHashMap<String, Object>();
        JQuickStyleDeclaration theme = themes.get(canvas.getThemeRef());
        if (theme != null) {
            resolved.putAll(theme.getProperties());
        }
        resolved.putAll(element.getStyle().getProperties());
        return new JQuickStyleDeclaration(resolved);
    }
}
