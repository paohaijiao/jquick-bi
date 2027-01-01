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
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderer;
import io.github.paohaijiao.bi.visual.theme.JQuickBITheme;
import io.github.paohaijiao.bi.visual.theme.JQuickBIThemeRegistry;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 内联 SVG 渲染器。产物为可独立解析的 XML 片段，供页面装配或导出使用。
 */
@Priority(100)
public class JQuickBISvgRenderer implements JQuickRenderer {

    private static final String FORMAT = "SVG";

    @Override
    public String getId() {
        return "jquick-bi-svg";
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
        require(chart, dataset);
        int width = chart.getWidth() > 0 ? chart.getWidth() : 640;
        int height = chart.getHeight() > 0 ? chart.getHeight() : 360;
        JQuickBITheme theme = JQuickBIThemeRegistry.resolve(chart.getTheme(), options);
        StringBuilder out = new StringBuilder();
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        out.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width)
                .append("\" height=\"").append(height)
                .append("\" viewBox=\"0 0 ").append(width).append(' ').append(height)
                .append("\" role=\"img\" data-chart-type=\"")
                .append(escape(chart.getType().name())).append("\">");
        out.append("<rect x=\"0\" y=\"0\" width=\"").append(width)
                .append("\" height=\"").append(height)
                .append("\" fill=\"").append(escape(theme.getBackground())).append("\"/>");
        if (chart.getTitle() != null && !chart.getTitle().trim().isEmpty()) {
            out.append("<text x=\"12\" y=\"24\" font-family=\"").append(escape(theme.getFontFamily()))
                    .append("\" font-size=\"").append(theme.getFontSize() + 4)
                    .append("\" fill=\"").append(escape(theme.getTextColor()))
                    .append("\">").append(escape(chart.getTitle())).append("</text>");
        }
        out.append("<g class=\"jquick-bi-grid\" stroke=\"").append(escape(theme.getGridColor()))
                .append("\" stroke-width=\"1\">");
        for (int i = 1; i < 5; i++) {
            int y = 40 + (height - 80) * i / 5;
            out.append("<line x1=\"12\" y1=\"").append(y).append("\" x2=\"")
                    .append(width - 12).append("\" y2=\"").append(y).append("\"/>");
        }
        out.append("</g>");

        List<JQuickSeries> series = chart.getSeries();
        if (!series.isEmpty()) {
            switch (chart.getType()) {
                case BAR:
                    renderBars(out, chart, series, theme, width, height);
                    break;
                case LINE:
                    renderLines(out, series, theme, width, height, false);
                    break;
                case PIE:
                    renderPie(out, series, theme, width, height);
                    break;
                case SCATTER:
                    renderLines(out, series, theme, width, height, true);
                    break;
                case HEATMAP:
                    renderHeatmap(out, series, theme, width, height);
                    break;
                case GAUGE:
                    renderGauge(out, series, theme, width, height);
                    break;
                case TABLE:
                default:
                    renderTable(out, chart, series, theme, width, height);
                    break;
            }
            renderLegend(out, series, theme, width);
        }
        out.append("</svg>");
        return new JQuickRenderResult(FORMAT, "image/svg+xml", fileName(chart, "svg"), out.toString().getBytes(StandardCharsets.UTF_8), width, height);
    }

    private static void renderPie(StringBuilder out, List<JQuickSeries> series,
                                  JQuickBITheme theme, int width, int height) {
        double total = 0D;
        for (JQuickSeries item : series) {
            for (Object value : item.getData()) {
                total += Math.max(0D, number(value));
            }
        }
        double cx = width / 2D;
        double cy = height / 2D + 10;
        double radius = Math.max(10D, Math.min(width, height) / 3D);
        double start = -Math.PI / 2D;
        if (total <= 0) {
            out.append("<circle class=\"jquick-bi-pie\" cx=\"").append(round(cx))
                    .append("\" cy=\"").append(round(cy)).append("\" r=\"")
                    .append(round(radius)).append("\" fill=\"none\" stroke=\"")
                    .append(escape(theme.color(0))).append("\"/>");
            return;
        }
        int colorIndex = 0;
        for (JQuickSeries item : series) {
            for (Object value : item.getData()) {
                double share = Math.max(0D, number(value)) / total;
                double end = start + share * Math.PI * 2D;
                double x1 = cx + radius * Math.cos(start);
                double y1 = cy + radius * Math.sin(start);
                double x2 = cx + radius * Math.cos(end);
                double y2 = cy + radius * Math.sin(end);
                out.append("<path class=\"jquick-bi-pie-slice\" d=\"M ").append(fmt(cx)).append(' ')
                        .append(fmt(cy)).append(" L ").append(fmt(x1)).append(' ').append(fmt(y1))
                        .append(" A ").append(fmt(radius)).append(' ').append(fmt(radius))
                        .append(" 0 ").append(share > 0.5D ? 1 : 0).append(" 1 ")
                        .append(fmt(x2)).append(' ').append(fmt(y2))
                        .append(" Z\" fill=\"").append(escape(seriesColor(item, theme, colorIndex++)))
                        .append("\"/>");
                start = end;
            }
        }
    }

    private static void renderBars(StringBuilder out, JQuickChart chart, List<JQuickSeries> series, JQuickBITheme theme, int width, int height) {
        double max = maxValue(series);
        int count = maxSeriesLength(series);
        if (count == 0) {
            return;
        }
        double slot = (width - 40D) / count;
        double barWidth = Math.max(2D, slot / Math.max(series.size(), 1) * 0.8D);
        int colorIndex = 0;
        for (JQuickSeries item : series) {
            int seriesIndex = series.indexOf(item);
            for (int i = 0; i < item.getData().size(); i++) {
                double value = Math.max(0D, number(item.getData().get(i)));
                double barHeight = max <= 0D ? 0D : value / max * (height - 90D);
                double x = 20D + i * slot + seriesIndex * barWidth;
                double y = height - 40D - barHeight;
                out.append("<rect class=\"jquick-bi-bar\" x=\"").append(fmt(x))
                        .append("\" y=\"").append(fmt(y)).append("\" width=\"")
                        .append(fmt(barWidth)).append("\" height=\"").append(fmt(barHeight))
                        .append("\" fill=\"").append(escape(seriesColor(item, theme, colorIndex++)))
                        .append("\"/>");
            }
        }
    }

    private static void renderLines(StringBuilder out, List<JQuickSeries> series, JQuickBITheme theme, int width, int height, boolean dotsOnly) {
        double max = maxValue(series);
        int count = maxSeriesLength(series);
        if (count == 0) {
            return;
        }
        int colorIndex = 0;
        for (JQuickSeries item : series) {
            String color = escape(seriesColor(item, theme, colorIndex++));
            StringBuilder points = new StringBuilder();
            for (int i = 0; i < item.getData().size(); i++) {
                double value = Math.max(0D, number(item.getData().get(i)));
                double x = count == 1 ? width / 2D : 20D + i * (width - 40D) / (count - 1);
                double y = max <= 0D ? height - 40D : height - 40D - value / max * (height - 90D);
                if (dotsOnly) {
                    out.append("<circle class=\"jquick-bi-scatter\" cx=\"").append(fmt(x))
                            .append("\" cy=\"").append(fmt(y))
                            .append("\" r=\"4\" fill=\"").append(escape(color)).append("\"/>");
                } else {
                    points.append(points.length() == 0 ? "" : " ")
                            .append(fmt(x)).append(',').append(fmt(y));
                }
            }
            if (!dotsOnly && points.length() > 0) {
                out.append("<polyline class=\"jquick-bi-line\" points=\"").append(points)
                        .append("\" fill=\"none\" stroke=\"").append(escape(color))
                        .append("\" stroke-width=\"2\"/>");
            }
        }
    }

    private static void renderHeatmap(StringBuilder out, List<JQuickSeries> series,
                                      JQuickBITheme theme, int width, int height) {
        int colorIndex = 0;
        for (JQuickSeries item : series) {
            String color = escape(seriesColor(item, theme, colorIndex++));
            for (int i = 0; i < item.getData().size(); i++) {
                double x = 20D + i * 36D;
                double opacity = 0.25D + Math.min(0.75D, Math.max(0D, number(item.getData().get(i))) / 100D);
                out.append("<rect class=\"jquick-bi-heat\" x=\"").append(fmt(x))
                        .append("\" y=\"40\" width=\"32\" height=\"32\" fill=\"")
                        .append(escape(color)).append("\" opacity=\"")
                        .append(fmt(opacity)).append("\"/>");
            }
        }
    }

    private static void renderGauge(StringBuilder out, List<JQuickSeries> series, JQuickBITheme theme, int width, int height) {
        double radius = Math.min(width, height) / 2D - 20D;
        double cx = width / 2D;
        double cy = height / 2D;
        out.append("<path class=\"jquick-bi-gauge-track\" d=\"M ")
                .append(fmt(cx - radius)).append(' ').append(fmt(cy))
                .append(" A ").append(fmt(radius)).append(' ').append(fmt(radius))
                .append(" 0 0 1 ").append(fmt(cx + radius)).append(' ').append(fmt(cy))
                .append("\" fill=\"none\" stroke=\"").append(escape(theme.getGridColor()))
                .append("\" stroke-width=\"12\"/>");
        double value = series.isEmpty() || series.get(0).getData().isEmpty()
                ? 0D : number(series.get(0).getData().get(0));
        double angle = Math.PI * Math.min(1D, Math.max(0D, value / 100D));
        out.append("<path class=\"jquick-bi-gauge-value\" d=\"M ")
                .append(fmt(cx - radius)).append(' ').append(fmt(cy))
                .append(" A ").append(fmt(radius)).append(' ').append(fmt(radius))
                .append(" 0 0 1 ").append(fmt(cx + radius * Math.cos(Math.PI - angle)))
                .append(' ').append(fmt(cy - radius * Math.sin(Math.PI - angle)))
                .append("\" fill=\"none\" stroke=\"")
                .append(escape(seriesColor(series.isEmpty() ? null : series.get(0), theme, 0)))
                .append("\" stroke-width=\"12\"/>");
    }

    private static void renderTable(StringBuilder out, JQuickChart chart, List<JQuickSeries> series,
                                    JQuickBITheme theme, int width, int height) {
        int rows = maxSeriesLength(series);
        if (rows == 0) {
            return;
        }
        int columnWidth = Math.max(40, (width - 30) / Math.max(1, series.size()));
        out.append("<g class=\"jquick-bi-table\" font-family=\"")
                .append(escape(theme.getFontFamily())).append("\" font-size=\"")
                .append(theme.getFontSize()).append("\" fill=\"")
                .append(escape(theme.getTextColor())).append("\">");
        for (int s = 0; s < series.size(); s++) {
            JQuickSeries item = series.get(s);
            out.append("<text x=\"").append(15 + s * columnWidth).append("\" y=\"50\" font-weight=\"bold\">")
                    .append(escape(item.getName())).append("</text>");
            for (int r = 0; r < item.getData().size() && r < rows; r++) {
                out.append("<text x=\"").append(15 + s * columnWidth).append("\" y=\"")
                        .append(70 + r * 18).append("\">")
                        .append(escape(String.valueOf(item.getData().get(r)))).append("</text>");
            }
        }
        out.append("</g>");
    }

    private static void renderLegend(StringBuilder out, List<JQuickSeries> series,
                                     JQuickBITheme theme, int width) {
        if (series.isEmpty()) {
            return;
        }
        out.append("<g class=\"jquick-bi-legend\" font-size=\"").append(theme.getFontSize())
                .append("\" fill=\"").append(escape(theme.getTextColor())).append("\">");
        int x = 12;
        int colorIndex = 0;
        for (JQuickSeries item : series) {
            String color = escape(seriesColor(item, theme, colorIndex++));
            out.append("<rect x=\"").append(x).append("\" y=\"8\" width=\"8\" height=\"8\" fill=\"")
                    .append(escape(color)).append("\"/>");
            out.append("<text x=\"").append(x + 12).append("\" y=\"16\">")
                    .append(escape(item.getName())).append("</text>");
            x += Math.max(60, (item.getName() == null ? 0 : item.getName().length() * 8) + 28);
            if (x > width - 40) {
                break;
            }
        }
        out.append("</g>");
    }

    private static double maxValue(List<JQuickSeries> series) {
        double max = 0D;
        for (JQuickSeries item : series) {
            for (Object value : item.getData()) {
                max = Math.max(max, number(value));
            }
        }
        return max;
    }

    private static int maxSeriesLength(List<JQuickSeries> series) {
        int max = 0;
        for (JQuickSeries item : series) {
            max = Math.max(max, item.getData().size());
        }
        return max;
    }

    private static List<Double> values(JQuickSeries series) {
        List<Double> result = new ArrayList<Double>();
        if (series != null) {
            for (Object value : series.getData()) {
                result.add(number(value));
            }
        }
        return result;
    }

    private static double number(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value == null) {
            return 0D;
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException failure) {
            return 0D;
        }
    }

    private static String seriesColor(JQuickSeries series, JQuickBITheme theme, int index) {
        if (series != null && series.getColor() != null && !series.getColor().trim().isEmpty()) {
            return series.getColor();
        }
        return theme.color(index);
    }

    private static String fileName(JQuickChart chart, String extension) {
        String id = chart.getId() == null || chart.getId().trim().isEmpty() ? "chart" : chart.getId();
        return id + "." + extension;
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static long round(double value) {
        return Math.round(value);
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

    private static void require(JQuickChart chart, JQuickBIDataSet dataset) {
        if (chart == null || dataset == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表与数据集不能为 null");
        }
    }
}
