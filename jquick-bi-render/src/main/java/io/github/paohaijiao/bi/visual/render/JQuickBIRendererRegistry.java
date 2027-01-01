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
package io.github.paohaijiao.bi.visual.render;

import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderer;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 渲染器查找入口。新增渲染器只需注册 SPI，不需要改动调用方。
 */
public final class JQuickBIRendererRegistry {

    private JQuickBIRendererRegistry() {
    }

    /**
     * 返回全部已注册渲染器。
     */
    public static List<JQuickRenderer> all() {
        List<JQuickRenderer> renderers = JQuickSpiRegistry.byPriority(JQuickRenderer.class);
        return Collections.unmodifiableList(renderers);
    }

    /**
     * 按图表类型与格式查找最高优先级渲染器。
     */
    public static JQuickRenderer find(JQuickChartType chartType, String format) {
        if (chartType == null || format == null || format.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表类型与渲染格式不能为空");
        }
        return JQuickSpiRegistry.highest(JQuickRenderer.class,
                renderer -> renderer != null && renderer.supports(chartType, format)).orElse(null);
    }

    /**
     * 执行渲染。
     */
    public static JQuickRenderResult render(JQuickChart chart, JQuickBIDataSet dataset,
                                             String format, Map<String, Object> options) {
        if (chart == null || dataset == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表与数据集不能为 null");
        }
        String key = format == null ? "" : format.toUpperCase(Locale.ROOT);
        JQuickRenderer renderer = find(chart.getType(), key);
        if (renderer == null) {
            throw JQuickBIException.of(JQuickErrorCode.RENDER_FAILED, "未找到渲染器: " + chart.getType() + " / " + key);
        }
        return renderer.render(chart, dataset, options);
    }
}
