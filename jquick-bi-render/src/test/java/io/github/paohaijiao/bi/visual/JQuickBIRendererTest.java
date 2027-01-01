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
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.visual.model.JQuickBIChartBuilder;
import io.github.paohaijiao.bi.visual.render.JQuickBIExcelRenderer;
import io.github.paohaijiao.bi.visual.render.JQuickBIPdfRenderer;
import io.github.paohaijiao.bi.visual.render.JQuickBIPngRenderer;
import io.github.paohaijiao.bi.visual.render.JQuickBISvgRenderer;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIRendererTest {

    @Test
    void svgRendererProducesXmlForEveryChartType() throws Exception {
        for (JQuickChartType type : JQuickChartType.values()) {
            JQuickChart chart = chart(type);
            JQuickRenderResult result = new JQuickBISvgRenderer().render(
                    chart, JQuickBITestSupport.dataSet(), Collections.<String, Object>emptyMap());
            String svg = new String(result.getContent(), StandardCharsets.UTF_8);
            Document document = parseXml(svg);
            assertEquals("svg", document.getDocumentElement().getTagName());
            assertEquals(type.name(), document.getDocumentElement().getAttribute("data-chart-type"));
            assertTrue(svg.contains(marker(type)), type.name() + " marker missing");
        }
    }

    @Test
    void pngRendererProducesReadableImage() throws Exception {
        JQuickRenderResult result = new JQuickBIPngRenderer().render(
                chart(JQuickChartType.BAR), JQuickBITestSupport.dataSet(), null);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(result.getContent()));
        assertNotNull(image);
        assertEquals(640, image.getWidth());
        assertEquals(360, image.getHeight());
    }

    @Test
    void pdfRendererProducesParseableDocument() throws Exception {
        JQuickRenderResult result = new JQuickBIPdfRenderer().render(
                chart(JQuickChartType.LINE), JQuickBITestSupport.dataSet(),
                JQuickBITestSupport.map("watermark", "test-watermark"));
        assertTrue(new String(result.getContent(), StandardCharsets.ISO_8859_1).startsWith("%PDF"));
        try (PDDocument document = Loader.loadPDF(result.getContent())) {
            assertEquals(1, document.getNumberOfPages());
        }
    }

    @Test
    void excelRendererProducesReadableWorkbook(@TempDir Path directory) throws Exception {
        JQuickRenderResult result = new JQuickBIExcelRenderer().render(
                chart(JQuickChartType.TABLE), JQuickBITestSupport.dataSet(), null);
        Path file = directory.resolve("chart.xlsx");
        Files.write(file, result.getContent());

        try (ZipFile zip = new ZipFile(file.toFile())) {
            assertNotNull(zip.getEntry("[Content_Types].xml"));
            assertNotNull(zip.getEntry("xl/workbook.xml"));
            assertNotNull(zip.getEntry("xl/worksheets/sheet1.xml"));
            assertNotNull(zip.getEntry("xl/worksheets/sheet2.xml"));

            ZipEntry sheet = zip.getEntry("xl/worksheets/sheet2.xml");
            String xml = new String(readAll(zip.getInputStream(sheet)), StandardCharsets.UTF_8);
            Document document = parseXml(xml);
            assertEquals("worksheet", document.getDocumentElement().getTagName());
            assertTrue(xml.contains("t=\"inlineStr\""));
            assertTrue(xml.contains("<v>120</v>") || xml.contains("<v>120.0</v>"));
        }
    }

    private static JQuickChart chart(JQuickChartType type) {
        return JQuickBIChartBuilder.chart()
                .id("chart-" + type.name())
                .title(type.name())
                .type(type)
                .size(640, 360)
                .theme("light")
                .series(JQuickBIChartBuilder.series("amount", type.name().toLowerCase(), "",
                        "#2563eb", Arrays.<Object>asList(30, 60, 90)))
                .option("categories", Arrays.asList("A", "B", "C"))
                .build();
    }

    private static String marker(JQuickChartType type) {
        switch (type) {
            case BAR:
                return "jquick-bi-bar";
            case LINE:
                return "jquick-bi-line";
            case PIE:
                return "jquick-bi-pie-slice";
            case SCATTER:
                return "jquick-bi-scatter";
            case HEATMAP:
                return "jquick-bi-heat";
            case GAUGE:
                return "jquick-bi-gauge-value";
            case TABLE:
            default:
                return "jquick-bi-table";
        }
    }

    private static Document parseXml(String xml) throws Exception {
        javax.xml.parsers.DocumentBuilderFactory factory =
                javax.xml.parsers.DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private static byte[] readAll(java.io.InputStream in) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) >= 0) {
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }
}
