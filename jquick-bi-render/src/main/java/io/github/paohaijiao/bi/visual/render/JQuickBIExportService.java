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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportSPI;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 图表导出编排。具体字节生成交给已注册的渲染器。
 */
@Priority(100)
public class JQuickBIExportService implements JQuickExportSPI {

    private static final List<String> FORMATS = Collections.unmodifiableList(Arrays.asList("SVG", "PNG", "PDF", "XLSX"));

    @Override
    public String getId() {
        return "jquick-bi-chart-export";
    }

    @Override
    public List<String> getSupportedFormats() {
        return new ArrayList<String>(FORMATS);
    }

    @Override
    public JQuickExportResult export(JQuickExportRequest request) {
        if (request == null || request.getChart() == null || request.getDataSet() == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED,
                    "导出请求、图表与数据集均不能为空");
        }
        String format = request.getFormat() == null ? "" : request.getFormat().toUpperCase();
        if (!FORMATS.contains(format)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID,
                    "不支持的导出格式: " + request.getFormat());
        }
        JQuickRenderResult rendered = JQuickBIRendererRegistry.render(request.getChart(), request.getDataSet(), format, request.getOptions());
        JQuickExportResult result = new JQuickExportResult();
        result.setFormat(format);
        result.setContent(rendered.getContent());
        result.setContentType(rendered.getContentType());
        result.setWidth(rendered.getWidth());
        result.setHeight(rendered.getHeight());
        String fileName = request.getFileName() == null || request.getFileName().trim().isEmpty() ? rendered.getFileName() : request.getFileName();
        result.setFileName(fileName);
        return result;
    }
}
