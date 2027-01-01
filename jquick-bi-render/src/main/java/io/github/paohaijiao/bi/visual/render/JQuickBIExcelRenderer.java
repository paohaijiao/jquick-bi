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
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.chart.config.JQuickSeries;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * XLSX 渲染器。使用 JDK ZIP 与 OOXML XML 生成可打开的工作簿，不引入 Excel 框架。
 */
@Priority(100)
public class JQuickBIExcelRenderer implements JQuickRenderer {

    private static final String FORMAT = "XLSX";

    private static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Override
    public String getId() {
        return "jquick-bi-excel";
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
    public JQuickRenderResult render(JQuickChart chart, JQuickBIDataSet dataset, Map<String, Object> options) {
        if (chart == null || dataset == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表与数据集不能为 null");
        }
        List<SheetData> sheets = createSheets(chart, dataset);
        byte[] content = writeWorkbook(sheets);
        String id = chart.getId() == null || chart.getId().trim().isEmpty() ? "chart" : chart.getId();
        int width = chart.getWidth() > 0 ? chart.getWidth() : 640;
        int height = chart.getHeight() > 0 ? chart.getHeight() : 360;
        return new JQuickRenderResult(FORMAT, CONTENT_TYPE, id + ".xlsx", content, width, height);
    }

    private static List<SheetData> createSheets(JQuickChart chart, JQuickBIDataSet dataset) {
        List<SheetData> sheets = new ArrayList<SheetData>();
        SheetData chartSheet = new SheetData("Chart");
        chartSheet.addHeaderRow("Category", "Series", "Value");
        List<?> categories = (List<?>) chart.getOptions().get("categories");
        for (int s = 0; s < chart.getSeries().size(); s++) {
            JQuickSeries series = chart.getSeries().get(s);
            for (int i = 0; i < series.getData().size(); i++) {
                Object category = categories != null && i < categories.size()
                        ? categories.get(i) : i + 1;
                chartSheet.addRow(category, series.getName(), series.getData().get(i));
            }
        }
        sheets.add(chartSheet);
        for (int t = 0; t < dataset.tableCount(); t++) {
            JQuickBIDataTable table = dataset.getTable(t);
            SheetData sheet = new SheetData(sheetName(table.getName(), t));
            List<String> headers = new ArrayList<String>();
            for (JQuickBIColumn column : table.getColumns()) {
                headers.add(column.getLabel() == null || column.getLabel().trim().isEmpty() ? column.getName() : column.getLabel());
            }
            sheet.addHeaderRow(headers.toArray());
            for (JQuickBIRow row : table.getRows()) {
                sheet.addRow(row.getValues().toArray());
            }
            sheets.add(sheet);
        }
        return sheets;
    }

    private static String sheetName(String source, int index) {
        String name = source == null || source.trim().isEmpty() ? "Data" + index : source;
        name = name.replaceAll("[\\\\/?*\\[\\]:]", "_");
        if (name.length() > 28) {
            name = name.substring(0, 28);
        }
        return name + "_" + index;
    }

    private static byte[] writeWorkbook(List<SheetData> sheets) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            write(zip, "[Content_Types].xml", contentTypes(sheets.size()));
            write(zip, "_rels/.rels", rootRelations());
            write(zip, "docProps/app.xml", appProperties(sheets.size()));
            write(zip, "xl/workbook.xml", workbook(sheets));
            write(zip, "xl/_rels/workbook.xml.rels", workbookRelations(sheets.size()));
            write(zip, "xl/styles.xml", styles());
            for (int i = 0; i < sheets.size(); i++) {
                write(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", sheets.get(i).toXml());
            }
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.RENDER_FAILED,
                    "XLSX 生成失败: " + failure.getMessage(), failure);
        }
        return bytes.toByteArray();
    }

    private static void write(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String contentTypes(int sheetCount) {
        StringBuilder out = new StringBuilder();
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        out.append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">");
        out.append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>");
        out.append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>");
        out.append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
        out.append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        out.append("<Override PartName=\"/docProps/app.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.extended-properties+xml\"/>");
        for (int i = 1; i <= sheetCount; i++) {
            out.append("<Override PartName=\"/xl/worksheets/sheet").append(i)
                    .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        out.append("</Types>");
        return out.toString();
    }

    private static String rootRelations() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties\" Target=\"docProps/app.xml\"/>"
                + "</Relationships>";
    }

    private static String appProperties(int sheetCount) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Properties xmlns=\"http://schemas.openxmlformats.org/officeDocument/2006/extended-properties\">"
                + "<Application>JQuick BI</Application><Sheets>" + sheetCount + "</Sheets></Properties>";
    }

    private static String workbook(List<SheetData> sheets) {
        StringBuilder out = new StringBuilder();
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        out.append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"");
        out.append(" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">");
        out.append("<sheets>");
        for (int i = 0; i < sheets.size(); i++) {
            out.append("<sheet name=\"").append(escape(sheets.get(i).getName()))
                    .append("\" sheetId=\"").append(i + 1)
                    .append("\" r:id=\"rId").append(i + 1).append("\"/>");
        }
        out.append("</sheets></workbook>");
        return out.toString();
    }

    private static String workbookRelations(int sheetCount) {
        StringBuilder out = new StringBuilder();
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        out.append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= sheetCount; i++) {
            out.append("<Relationship Id=\"rId").append(i)
                    .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
                    .append(i).append(".xml\"/>");
        }
        out.append("<Relationship Id=\"rId").append(sheetCount + 1)
                .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        out.append("</Relationships>");
        return out.toString();
    }

    private static String styles() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF2563EB\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"1\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/></cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>";
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '&') {
                out.append("&amp;");
            } else if (ch == '<') {
                out.append("&lt;");
            } else if (ch == '>') {
                out.append("&gt;");
            } else if (ch == '"') {
                out.append("&quot;");
            } else if (ch == '\'') {
                out.append("&apos;");
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    private static String columnName(int index) {
        StringBuilder out = new StringBuilder();
        int value = index;
        while (value >= 0) {
            out.insert(0, (char) ('A' + value % 26));
            value = value / 26 - 1;
        }
        return out.toString();
    }

    /**
     * 单张工作表的数据缓冲。
     */
    private static final class SheetData {

        private final String name;
        private final List<List<Object>> rows = new ArrayList<List<Object>>();
        private int headerColumns;

        private SheetData(String name) {
            this.name = name;
        }

        private String getName() {
            return name;
        }

        private void addHeaderRow(Object... values) {
            List<Object> row = new ArrayList<Object>();
            for (Object value : values) {
                row.add(value);
            }
            rows.add(row);
            headerColumns = row.size();
        }

        private void addRow(Object... values) {
            List<Object> row = new ArrayList<Object>();
            for (Object value : values) {
                row.add(value);
            }
            rows.add(row);
        }

        private String toXml() {
            StringBuilder out = new StringBuilder();
            out.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
            out.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
            out.append("<sheetData>");
            for (int r = 0; r < rows.size(); r++) {
                List<Object> row = rows.get(r);
                out.append("<row r=\"").append(r + 1).append("\">");
                for (int c = 0; c < row.size(); c++) {
                    String reference = columnName(c) + (r + 1);
                    int style = r == 0 && c < headerColumns ? 1 : 0;
                    out.append(cell(reference, row.get(c), style));
                }
                out.append("</row>");
            }
            out.append("</sheetData></worksheet>");
            return out.toString();
        }

        private static String cell(String reference, Object value, int style) {
            String styleAttribute = style == 0 ? "" : " s=\"1\"";
            if (value == null || "".equals(value)) {
                return "<c r=\"" + reference + "\"" + styleAttribute + "/>";
            }
            if (value instanceof Number) {
                return "<c r=\"" + reference + "\"" + styleAttribute + "><v>"
                        + String.format(Locale.ROOT, "%s", value) + "</v></c>";
            }
            return "<c r=\"" + reference + "\"" + styleAttribute
                    + " t=\"inlineStr\"><is><t>" + escape(String.valueOf(value))
                    + "</t></is></c>";
        }
    }
}
