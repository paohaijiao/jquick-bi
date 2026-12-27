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
package io.github.paohaijiao.bi.visual.model;

import io.github.paohaijiao.bi.core.chart.config.JQuickAxis;
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.chart.config.JQuickDataLabel;
import io.github.paohaijiao.bi.core.chart.config.JQuickLegend;
import io.github.paohaijiao.bi.core.chart.config.JQuickSeries;
import io.github.paohaijiao.bi.core.chart.config.JQuickTooltip;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 图表模型构建与 JSON 读写入口。模型类型定义在 core，本类只提供构造与序列化辅助。
 */
public final class JQuickBIChartBuilder {

    private JQuickBIChartBuilder() {
    }

    public static Builder chart() {
        return new Builder();
    }

    public static JQuickAxis axis(String name, String type, String position, JQuickFieldMeta field) {
        JQuickAxis axis = new JQuickAxis();
        axis.setName(name);
        axis.setType(type);
        axis.setPosition(position);
        axis.setField(field);
        return axis;
    }

    public static JQuickSeries series(String name, String type, String group, String color, List<Object> data) {
        JQuickSeries series = new JQuickSeries();
        series.setName(name);
        series.setType(type);
        series.setGroup(group);
        series.setColor(color);
        series.setData(data == null ? new ArrayList<Object>() : data);
        return series;
    }

    public static JQuickLegend legend(boolean visible, String position, String orientation) {
        JQuickLegend legend = new JQuickLegend();
        legend.setVisible(visible);
        legend.setPosition(position);
        legend.setOrientation(orientation);
        return legend;
    }

    public static JQuickTooltip tooltip(boolean visible, String trigger, String format) {
        JQuickTooltip tooltip = new JQuickTooltip();
        tooltip.setVisible(visible);
        tooltip.setTrigger(trigger);
        tooltip.setFormat(format);
        return tooltip;
    }

    public static JQuickDataLabel dataLabel(boolean visible, String position, String format) {
        JQuickDataLabel label = new JQuickDataLabel();
        label.setVisible(visible);
        label.setPosition(position);
        label.setFormat(format);
        return label;
    }

    /**
     * 把图表模型序列化为 JSON。
     */
    public static String toJson(JQuickChart chart) {
        require(chart);
        return JQuickJsonUtils.toJson(chart);
    }

    /**
     * 从 JSON 还原图表模型。
     */
    public static JQuickChart fromJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表 JSON 不能为空");
        }
        JQuickChart chart = JQuickJsonUtils.fromJson(json, JQuickChart.class);
        if (chart == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "图表 JSON 无法还原");
        }
        return chart;
    }

    private static void require(JQuickChart chart) {
        if (chart == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表模型不能为 null");
        }
    }

    /**
     * 图表构建器。
     */
    public static final class Builder {

        private final JQuickChart chart = new JQuickChart();

        private final List<JQuickAxis> axes = new ArrayList<JQuickAxis>();

        private final List<JQuickSeries> series = new ArrayList<JQuickSeries>();

        private final Map<String, Object> options = new LinkedHashMap<String, Object>();

        private Builder() {
        }

        public Builder id(String id) {
            chart.setId(id);
            return this;
        }

        public Builder title(String title) {
            chart.setTitle(title);
            return this;
        }

        public Builder type(JQuickChartType type) {
            chart.setType(type);
            return this;
        }

        public Builder size(int width, int height) {
            chart.setWidth(width);
            chart.setHeight(height);
            return this;
        }

        public Builder theme(String theme) {
            chart.setTheme(theme);
            return this;
        }

        public Builder axis(JQuickAxis axis) {
            if (axis != null) {
                axes.add(axis);
            }
            return this;
        }

        public Builder series(JQuickSeries item) {
            if (item != null) {
                series.add(item);
            }
            return this;
        }

        public Builder legend(JQuickLegend legend) {
            chart.setLegend(legend);
            return this;
        }

        public Builder tooltip(JQuickTooltip tooltip) {
            chart.setTooltip(tooltip);
            return this;
        }

        public Builder dataLabel(JQuickDataLabel label) {
            chart.setDataLabel(label);
            return this;
        }

        public Builder option(String name, Object value) {
            options.put(name, value);
            return this;
        }

        public JQuickChart build() {
            if (chart.getType() == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表类型不能为空");
            }
            if (chart.getWidth() <= 0 || chart.getHeight() <= 0) {
                chart.setWidth(640);
                chart.setHeight(360);
            }
            chart.setAxes(axes);
            chart.setSeries(series);
            chart.setOptions(options);
            return chart;
        }
    }
}
