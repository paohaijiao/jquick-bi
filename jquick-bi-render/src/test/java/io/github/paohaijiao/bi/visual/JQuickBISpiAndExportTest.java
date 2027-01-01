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
package io.github.paohaijiao.bi.visual;

import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.spi.element.JQuickComponentTranslator;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportSPI;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderer;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.visual.model.JQuickBIChartBuilder;
import io.github.paohaijiao.bi.visual.render.JQuickBIRendererRegistry;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBISpiAndExportTest {

    @Test
    void renderersTranslatorsAndExportAreRegistered() {
        List<JQuickRenderer> renderers = JQuickBIRendererRegistry.all();
        assertTrue(renderers.size() >= 4);
        assertNotNull(JQuickBIRendererRegistry.find(JQuickChartType.BAR, "SVG"));
        assertNotNull(JQuickBIRendererRegistry.find(JQuickChartType.BAR, "PNG"));
        assertNotNull(JQuickBIRendererRegistry.find(JQuickChartType.BAR, "PDF"));
        assertNotNull(JQuickBIRendererRegistry.find(JQuickChartType.BAR, "XLSX"));
        assertTrue(JQuickSpiRegistry.highest(JQuickComponentTranslator.class).isPresent());
        assertTrue(JQuickSpiRegistry.highest(JQuickExportSPI.class).isPresent());
    }

    @Test
    void exportServiceProducesAllSupportedFormats() {
        JQuickExportSPI service = JQuickSpiRegistry.highest(JQuickExportSPI.class).orElse(null);
        assertNotNull(service);
        assertEquals(4, service.getSupportedFormats().size());

        JQuickChart chart = JQuickBIChartBuilder.chart()
                .id("export-chart")
                .title("导出")
                .type(JQuickChartType.BAR)
                .size(640, 360)
                .series(JQuickBIChartBuilder.series("amount", "bar", "", "#2563eb",
                        Arrays.<Object>asList(1, 2)))
                .build();
        for (String format : service.getSupportedFormats()) {
            JQuickExportRequest request = new JQuickExportRequest();
            request.setFormat(format);
            request.setChart(chart);
            request.setDataSet(JQuickBITestSupport.dataSet());
            request.setOptions(JQuickBITestSupport.map("watermark", "test"));
            JQuickExportResult result = service.export(request);
            assertEquals(format, result.getFormat());
            assertNotNull(result.getContent());
            assertTrue(result.getContent().length > 0);
            assertTrue(result.getSize() > 0);
        }
    }
}
