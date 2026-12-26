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
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 导出请求。由服务端组装并交给导出 SPI，具体渲染由可视化模块完成。
 *
 * <p>线程安全：选项映射返回不可修改视图。</p>
 */
@Data
public class JQuickExportRequest {

    private String format;

    private String fileName;

    private String canvasId;

    private JQuickChart chart;

    private JQuickBIDataSet dataSet;

    private JQuickBIContext context;

    private Map<String, Object> options = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickExportRequest() {
    }

    /**
     * 设置目标格式。
     *
     * @param format 格式标识，不可为空
     */
    public void setFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "导出格式不能为空");
        }
        this.format = format;
    }

    /**
     * 返回导出选项的不可修改视图。
     *
     * @return 导出选项
     */
    public Map<String, Object> getOptions() {
        return Collections.unmodifiableMap(options);
    }

    /**
     * 设置导出选项。
     *
     * @param options 导出选项，不可为 null
     */
    public void setOptions(Map<String, Object> options) {
        if (options == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "导出选项不能为 null");
        }
        this.options = new LinkedHashMap<String, Object>(options);
    }
}
