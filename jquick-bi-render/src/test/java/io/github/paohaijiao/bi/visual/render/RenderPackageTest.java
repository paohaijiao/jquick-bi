/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
import io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.visual.model.JQuickBIChartBuilder;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/visual/render 包的业务语义测试。
 */
class RenderPackageTest {

    /**
     * 校验注册器查找 SVG 渲染器并产出内容。
     */
    @Test
    void registryFindsSvgRendererAndProducesContent() {
        assertNotNull(JQuickBIRendererRegistry.find(JQuickChartType.BAR, "SVG"));
        JQuickRenderResult result = JQuickBIRendererRegistry.render(
                JQuickBIChartBuilder.chart().id("chart-1").type(JQuickChartType.BAR).build(),
                JQuickBITestSupport.dataSet(), "SVG", Collections.<String, Object>emptyMap());
        assertNotNull(result);
        assertTrue(result.getContent().length > 0);
    }

    /**
     * 校验注册器拒绝空白查找参数与 null 图表或数据集。
     */
    @Test
    void registryRejectsBlankLookupArgumentsAndNullChartOrDataset() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIRendererRegistry.find(null, "SVG")).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIRendererRegistry.find(JQuickChartType.BAR, " ")).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIRendererRegistry.render(null, JQuickBITestSupport.dataSet(),
                                "SVG", Collections.<String, Object>emptyMap())).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIRendererRegistry.render(chart(), null,
                                "SVG", Collections.<String, Object>emptyMap())).getErrorCode());
    }

    /**
     * 校验格式无对应渲染器时报告渲染失败。
     */
    @Test
    void registryReportsFailureWhenFormatHasNoRenderer() {
        assertEquals(JQuickErrorCode.RENDER_FAILED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIRendererRegistry.render(chart(), JQuickBITestSupport.dataSet(),
                                "UNKNOWN", Collections.<String, Object>emptyMap())).getErrorCode());
    }

    /**
     * 校验导出服务覆盖四种格式并支持自定义文件名。
     */
    @Test
    void exportServiceCoversFourFormatsAndHonorsCustomFileName() {
        JQuickBIExportService service = new JQuickBIExportService();
        assertEquals("jquick-bi-chart-export", service.getId());
        assertEquals(java.util.Arrays.asList("SVG", "PNG", "PDF", "XLSX"), service.getSupportedFormats());

        JQuickExportRequest request = new JQuickExportRequest();
        request.setFormat("svg");
        request.setFileName("销售看板.svg");
        request.setChart(chart());
        request.setDataSet(JQuickBITestSupport.dataSet());

        JQuickExportResult result = service.export(request);
        assertEquals("SVG", result.getFormat());
        assertEquals("销售看板.svg", result.getFileName());
        assertTrue(result.getContent().length > 0);
    }

    /**
     * 校验导出服务拒绝空请求与不支持的格式。
     */
    @Test
    void exportServiceRejectsMissingRequestAndUnsupportedFormat() {
        JQuickBIExportService service = new JQuickBIExportService();
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> service.export(null)).getErrorCode());

        JQuickExportRequest request = new JQuickExportRequest();
        request.setFormat("DOC");
        request.setChart(chart());
        request.setDataSet(JQuickBITestSupport.dataSet());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> service.export(request)).getErrorCode());
    }

    private static JQuickChart chart() {
        return JQuickBIChartBuilder.chart().id("chart-export").type(JQuickChartType.BAR).build();
    }
}
