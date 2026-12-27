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

import com.github.paohaijiao.executor.JQuickPdfFactory;
import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderer;

import java.io.IOException;
import java.util.Map;

/**
 * PDF 渲染器。图表内容通过 jquick-pdf 模板生成，本模块只负责组装模板与变量。
 */
@Priority(100)
public class JQuickBIPdfRenderer implements JQuickRenderer {

    private static final String FORMAT = "PDF";

    @Override
    public String getId() {
        return "jquick-bi-pdf";
    }

    @Override
    public String getFormat() {
        return FORMAT;
    }

    @Override
    public boolean supports(JQuickChartType chartType, String format) {
        return chartType != null && FORMAT.equalsIgnoreCase(format);
    }

    @Override
    public JQuickRenderResult render(JQuickChart chart, JQuickBIDataSet dataset,
                                     Map<String, Object> options) {
        if (chart == null || dataset == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表与数据集不能为 null");
        }
        int width = chart.getWidth() > 0 ? chart.getWidth() : 640;
        int height = chart.getHeight() > 0 ? chart.getHeight() : 360;
        String title = chart.getTitle() == null || chart.getTitle().trim().isEmpty()
                ? "JQuick BI Chart" : chart.getTitle();
        StringBuilder template = new StringBuilder();
        template.append("<pdf><body>");
        template.append("<h1 style=\"fontSize:20;fontColor:#1f2937\">'").append(title).append("'</h1>");
        template.append("<p>'Chart Type: '${chartType}</p>");
        template.append("<p>'Series Count: '${seriesCount}</p>");
        template.append("<p>'Data Points: '${dataPoints}</p>");
        template.append("<p>'Footer: '${footer}</p>");
        template.append("</body></pdf>");

        String watermark = options == null || options.get("watermark") == null
                ? "JQuick BI" : String.valueOf(options.get("watermark"));
        byte[] content;
        try {
            content = JQuickPdfFactory.create()
                    .bind("chartType", chart.getType().name())
                    .bind("seriesCount", chart.getSeries().size())
                    .bind("dataPoints", dataPoints(chart))
                    .bind("footer", watermark)
                    .executeContent(template.toString());
        } catch (IOException | RuntimeException failure) {
            throw JQuickBIException.of(JQuickErrorCode.RENDER_FAILED,
                    "PDF 生成失败: " + failure.getMessage(), failure);
        }
        String id = chart.getId() == null || chart.getId().trim().isEmpty() ? "chart" : chart.getId();
        return new JQuickRenderResult(FORMAT, "application/pdf", id + ".pdf",
                content, width, height);
    }

    private static int dataPoints(JQuickChart chart) {
        int count = 0;
        for (int i = 0; i < chart.getSeries().size(); i++) {
            count += chart.getSeries().get(i).getData().size();
        }
        return count;
    }
}
