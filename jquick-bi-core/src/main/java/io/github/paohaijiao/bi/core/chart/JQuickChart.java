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
package io.github.paohaijiao.bi.core.chart;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.*;

/**
 * 图表模型。
 *
 * <p>线程安全：子对象清单返回不可变视图。</p>
 */
public class JQuickChart {

    private String id;

    private String title;

    private JQuickChartType type;

    private int width;

    private int height;

    private String theme;

    private List<JQuickAxis> axes = new ArrayList<JQuickAxis>();

    private List<JQuickSeries> series = new ArrayList<JQuickSeries>();

    private JQuickLegend legend;

    private JQuickTooltip tooltip;

    private JQuickDataLabel dataLabel;

    private Map<String, Object> options = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickChart() {
    }

    /**
     * 返回图表标识。
     *
     * @return 图表标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置图表标识。
     *
     * @param id 图表标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回图表标题。
     *
     * @return 图表标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置图表标题。
     *
     * @param title 图表标题
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 返回图表类型。
     *
     * @return 图表类型
     */
    public JQuickChartType getType() {
        return type;
    }

    /**
     * 设置图表类型。
     *
     * @param type 图表类型，不可为 null
     */
    public void setType(JQuickChartType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表类型不能为 null");
        }
        this.type = type;
    }

    /**
     * 返回渲染宽度。
     *
     * @return 渲染宽度
     */
    public int getWidth() {
        return width;
    }

    /**
     * 设置渲染宽度。
     *
     * @param width 渲染宽度，需大于 0
     */
    public void setWidth(int width) {
        if (width <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "图表宽度必须大于 0");
        }
        this.width = width;
    }

    /**
     * 返回渲染高度。
     *
     * @return 渲染高度
     */
    public int getHeight() {
        return height;
    }

    /**
     * 设置渲染高度。
     *
     * @param height 渲染高度，需大于 0
     */
    public void setHeight(int height) {
        if (height <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "图表高度必须大于 0");
        }
        this.height = height;
    }

    /**
     * 返回主题引用。
     *
     * @return 主题引用
     */
    public String getTheme() {
        return theme;
    }

    /**
     * 设置主题引用。
     *
     * @param theme 主题引用
     */
    public void setTheme(String theme) {
        this.theme = theme;
    }

    /**
     * 返回坐标轴清单的不可变视图。
     *
     * @return 坐标轴清单
     */
    public List<JQuickAxis> getAxes() {
        return Collections.unmodifiableList(axes);
    }

    /**
     * 设置坐标轴清单。
     *
     * @param axes 坐标轴清单，不可为 null
     */
    public void setAxes(List<JQuickAxis> axes) {
        if (axes == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "坐标轴清单不能为 null");
        }
        this.axes = new ArrayList<JQuickAxis>(axes);
    }

    /**
     * 返回数据序列清单的不可变视图。
     *
     * @return 数据序列清单
     */
    public List<JQuickSeries> getSeries() {
        return Collections.unmodifiableList(series);
    }

    /**
     * 设置数据序列清单。
     *
     * @param series 数据序列清单，不可为 null
     */
    public void setSeries(List<JQuickSeries> series) {
        if (series == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据序列清单不能为 null");
        }
        this.series = new ArrayList<JQuickSeries>(series);
    }

    /**
     * 返回图例配置。
     *
     * @return 图例配置
     */
    public JQuickLegend getLegend() {
        return legend;
    }

    /**
     * 设置图例配置。
     *
     * @param legend 图例配置
     */
    public void setLegend(JQuickLegend legend) {
        this.legend = legend;
    }

    /**
     * 返回提示框配置。
     *
     * @return 提示框配置
     */
    public JQuickTooltip getTooltip() {
        return tooltip;
    }

    /**
     * 设置提示框配置。
     *
     * @param tooltip 提示框配置
     */
    public void setTooltip(JQuickTooltip tooltip) {
        this.tooltip = tooltip;
    }

    /**
     * 返回数据标签配置。
     *
     * @return 数据标签配置
     */
    public JQuickDataLabel getDataLabel() {
        return dataLabel;
    }

    /**
     * 设置数据标签配置。
     *
     * @param dataLabel 数据标签配置
     */
    public void setDataLabel(JQuickDataLabel dataLabel) {
        this.dataLabel = dataLabel;
    }

    /**
     * 返回附加渲染选项的不可修改视图。
     *
     * @return 渲染选项
     */
    public Map<String, Object> getOptions() {
        return Collections.unmodifiableMap(options);
    }

    /**
     * 设置附加渲染选项。
     *
     * @param options 渲染选项，不可为 null
     */
    public void setOptions(Map<String, Object> options) {
        if (options == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "渲染选项不能为 null");
        }
        this.options = new LinkedHashMap<String, Object>(options);
    }
}
