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
package io.github.paohaijiao.bi.core.spi.render;

import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;

import java.util.Map;

/**
 * 图表渲染 SPI。SVG、PNG、PDF、Excel 等实现由可视化模块注册。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickRenderer {

    /**
     * 返回渲染器标识。
     *
     * @return 渲染器标识
     */
    String getId();

    /**
     * 返回产物格式标识。
     *
     * @return 格式标识
     */
    String getFormat();

    /**
     * 判断是否支持指定图表与格式。
     *
     * @param chartType 图表类型
     * @param format    格式标识
     * @return 支持返回 true
     */
    boolean supports(JQuickChartType chartType, String format);

    /**
     * 执行渲染。
     *
     * @param chart   图表模型，不可为 null
     * @param dataset 数据集，不可为 null
     * @param options 渲染选项
     * @return 渲染产物
     * @throws JQuickBIException 图表或数据集为空、渲染失败
     */
    JQuickRenderResult render(JQuickChart chart, JQuickBIDataSet dataset, Map<String, Object> options);
}
