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

import io.github.paohaijiao.bi.core.chart.config.JQuickAxis;
import io.github.paohaijiao.bi.core.chart.config.JQuickDataLabel;
import io.github.paohaijiao.bi.core.chart.config.JQuickLegend;
import io.github.paohaijiao.bi.core.chart.config.JQuickSeries;
import io.github.paohaijiao.bi.core.chart.config.JQuickTooltip;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.*;
import lombok.Data;
/**
 * 图表模型。
 *
 * <p>线程安全：子对象清单返回不可变视图。</p>
 */
@Data
public class JQuickChart {

    private String id;

    private String title;

    private JQuickChartType type;

    /**
     * SPI 扩展类型标识。当类型未纳入内置枚举时使用，例如第三方雷达图类型。
     */
    private String typeKey;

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
     * 设置 SPI 扩展类型标识。
     *
     * @param typeKey 扩展类型标识，不可为空
     */
    public void setTypeKey(String typeKey) {
        if (typeKey == null || typeKey.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "扩展类型标识不能为空");
        }
        this.typeKey = typeKey.trim();
    }

    /**
     * 返回有效类型标识：内置类型返回枚举名，扩展类型返回 typeKey。
     *
     * @return 类型标识，未设置返回 null
     */
    public String getEffectiveType() {
        if (typeKey != null && !typeKey.trim().isEmpty()) {
            return typeKey;
        }
        return type == null ? null : type.name();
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
