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
package io.github.paohaijiao.bi.visual.layout;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import lombok.Data;

import java.util.Map;

/**
 * 按画布元素尺寸、DPI 与缩放系数计算渲染尺寸和断点。
 */
public final class JQuickBIChartSizer {

    private JQuickBIChartSizer() {
    }

    /**
     * 计算渲染尺寸。
     *
     * @param element 画布元素，不可为 null
     * @param options 渲染选项，允许为空
     * @return 渲染尺寸
     */
    public static JQuickBIRenderSize resolve(JQuickCanvasElement element, Map<String, Object> options) {
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布元素不能为 null");
        }
        int width = Math.max(1, element.getWidth());
        int height = Math.max(1, element.getHeight());
        double dpi = number(options, "dpi", 96D);
        double scale = number(options, "scale", 1D);
        if (dpi <= 0 || scale <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "DPI 与缩放系数必须大于 0");
        }
        int renderWidth = Math.max(1, (int) Math.round(width * dpi / 96D * scale));
        int renderHeight = Math.max(1, (int) Math.round(height * dpi / 96D * scale));
        String breakpoint = width < 480 ? "small" : (width < 960 ? "medium" : "large");
        return new JQuickBIRenderSize(width, height, renderWidth, renderHeight, dpi, breakpoint);
    }

    private static double number(Map<String, Object> options, String key, double fallback) {
        if (options == null) {
            return fallback;
        }
        Object value = options.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value != null) {
            try {
                return Double.parseDouble(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    /**
     * 渲染尺寸结果。
     */
    @Data
    public static final class JQuickBIRenderSize {

        private final int logicalWidth;

        private final int logicalHeight;

        private final int renderWidth;

        private final int renderHeight;

        private final double dpi;

        private final String breakpoint;

        private JQuickBIRenderSize(int logicalWidth, int logicalHeight, int renderWidth, int renderHeight, double dpi, String breakpoint) {
            this.logicalWidth = logicalWidth;
            this.logicalHeight = logicalHeight;
            this.renderWidth = renderWidth;
            this.renderHeight = renderHeight;
            this.dpi = dpi;
            this.breakpoint = breakpoint;
        }

    }
}
