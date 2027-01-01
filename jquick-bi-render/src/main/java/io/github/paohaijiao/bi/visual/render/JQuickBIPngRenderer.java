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

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * PNG 位图渲染器。使用 JDK 自带 AWT 与 ImageIO，不引入第三方绘图框架。
 */
@Priority(100)
public class JQuickBIPngRenderer implements JQuickRenderer {

    private static final String FORMAT = "PNG";

    @Override
    public String getId() {
        return "jquick-bi-png";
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
        JQuickBITheme theme = JQuickBIThemeRegistry.resolve(chart.getTheme(), options);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(color(theme.getBackground(), Color.WHITE));
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(color(theme.getTextColor(), Color.DARK_GRAY));
            graphics.setFont(new Font(theme.getFontFamily(), Font.PLAIN, Math.max(10, theme.getFontSize())));
            if (chart.getTitle() != null && !chart.getTitle().trim().isEmpty()) {
                graphics.drawString(chart.getTitle(), 12, 22);
            }
            graphics.setColor(color(theme.getGridColor(), Color.LIGHT_GRAY));
            for (int i = 1; i < 5; i++) {
                int y = 40 + (height - 80) * i / 5;
                graphics.drawLine(12, y, width - 12, y);
            }
            draw(graphics, chart, theme, width, height);
        } finally {
            graphics.dispose();
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", out);
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.RENDER_FAILED, "PNG 编码失败", failure);
        }
        byte[] content = out.toByteArray();
        String id = chart.getId() == null || chart.getId().trim().isEmpty()
                ? "chart" : chart.getId();
        return new JQuickRenderResult(FORMAT, "image/png", id + ".png",
                content, width, height);
    }

    private static void draw(Graphics2D graphics, JQuickChart chart, JQuickBITheme theme,
                             int width, int height) {
        List<JQuickSeries> series = chart.getSeries();
        if (series.isEmpty()) {
            return;
        }
        double max = max(series);
        int colorIndex = 0;
        switch (chart.getType()) {
            case BAR:
                drawBars(graphics, series, theme, width, height, max);
                return;
            case LINE:
                drawLines(graphics, series, theme, width, height, max, false);
                return;
            case SCATTER:
                drawLines(graphics, series, theme, width, height, max, true);
                return;
            case PIE:
                drawPie(graphics, series, theme, width, height);
                return;
            case HEATMAP:
                drawHeatmap(graphics, series, theme, width, height);
                return;
            case GAUGE:
                drawGauge(graphics, series, theme, width, height);
                return;
            case TABLE:
            default:
                drawTable(graphics, series, theme, width, height);
                return;
        }
    }

    private static void drawBars(Graphics2D graphics, List<JQuickSeries> series,
                                 JQuickBITheme theme, int width, int height, double max) {
        int count = length(series);
        if (count == 0) {
            return;
        }
        double slot = (width - 40D) / count;
        int s = 0;
        for (JQuickSeries item : series) {
            Color color = color(seriesColor(item, theme, s++), Color.BLUE);
            graphics.setColor(color);
            for (int i = 0; i < item.getData().size(); i++) {
                double value = Math.max(0D, number(item.getData().get(i)));
                int barHeight = max <= 0D ? 0 : (int) (value / max * (height - 90));
                int x = (int) (20 + i * slot + s * 4D);
                graphics.fillRect(x, height - 40 - barHeight, Math.max(2, (int) slot - 6), barHeight);
            }
        }
    }

    private static void drawLines(Graphics2D graphics, List<JQuickSeries> series,
                                  JQuickBITheme theme, int width, int height,
                                  double max, boolean dotsOnly) {
        int count = length(series);
        if (count == 0) {
            return;
        }
        graphics.setStroke(new BasicStroke(2F));
        int s = 0;
        for (JQuickSeries item : series) {
            graphics.setColor(color(seriesColor(item, theme, s++), Color.BLUE));
            int previousX = 0;
            int previousY = 0;
            for (int i = 0; i < item.getData().size(); i++) {
                double value = Math.max(0D, number(item.getData().get(i)));
                int x = count == 1 ? width / 2 : (int) (20 + i * (width - 40D) / (count - 1));
                int y = max <= 0D ? height - 40 : (int) (height - 40 - value / max * (height - 90));
                if (dotsOnly) {
                    graphics.fillOval(x - 4, y - 4, 8, 8);
                } else {
                    if (i > 0) {
                        graphics.drawLine(previousX, previousY, x, y);
                    }
                    previousX = x;
                    previousY = y;
                }
            }
        }
    }

    private static void drawPie(Graphics2D graphics, List<JQuickSeries> series,
                                JQuickBITheme theme, int width, int height) {
        double total = 0D;
        for (JQuickSeries item : series) {
            for (Object value : item.getData()) {
                total += Math.max(0D, number(value));
            }
        }
        int diameter = Math.max(20, Math.min(width, height) - 100);
        int x = (width - diameter) / 2;
        int y = 50;
        if (total <= 0) {
            graphics.setColor(color(theme.getGridColor(), Color.LIGHT_GRAY));
            graphics.drawOval(x, y, diameter, diameter);
            return;
        }
        int start = 0;
        int index = 0;
        for (JQuickSeries item : series) {
            for (Object value : item.getData()) {
                int extent = (int) Math.round(Math.max(0D, number(value)) / total * 360D);
                graphics.setColor(color(seriesColor(item, theme, index++), Color.BLUE));
                graphics.fillArc(x, y, diameter, diameter, start, extent);
                start += extent;
            }
        }
    }

    private static void drawHeatmap(Graphics2D graphics, List<JQuickSeries> series,
                                    JQuickBITheme theme, int width, int height) {
        int index = 0;
        for (JQuickSeries item : series) {
            Color base = color(seriesColor(item, theme, index++), Color.BLUE);
            for (int i = 0; i < item.getData().size(); i++) {
                int alpha = (int) (60 + Math.min(190D, Math.max(0D, number(item.getData().get(i)))));
                graphics.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(),
                        Math.min(255, alpha)));
                graphics.fillRect(20 + i * 36, 50, 32, Math.max(20, height - 100));
            }
        }
    }

    private static void drawGauge(Graphics2D graphics, List<JQuickSeries> series,
                                  JQuickBITheme theme, int width, int height) {
        int diameter = Math.max(40, Math.min(width, height) - 100);
        int x = (width - diameter) / 2;
        int y = 50;
        graphics.setColor(color(theme.getGridColor(), Color.LIGHT_GRAY));
        graphics.setStroke(new BasicStroke(10F));
        graphics.drawArc(x, y, diameter, diameter, 0, 180);
        double value = series.isEmpty() || series.get(0).getData().isEmpty()
                ? 0D : number(series.get(0).getData().get(0));
        graphics.setColor(color(seriesColor(series.isEmpty() ? null : series.get(0), theme, 0), Color.BLUE));
        graphics.drawArc(x, y, diameter, diameter, 0, (int) (180 * Math.min(1D, Math.max(0D, value / 100D))));
        graphics.setStroke(new BasicStroke(1F));
    }

    private static void drawTable(Graphics2D graphics, List<JQuickSeries> series,
                                  JQuickBITheme theme, int width, int height) {
        int columnWidth = Math.max(50, (width - 30) / Math.max(1, series.size()));
        int s = 0;
        for (JQuickSeries item : series) {
            int x = 15 + s++ * columnWidth;
            graphics.drawString(item.getName() == null ? "" : item.getName(), x, 50);
            for (int r = 0; r < item.getData().size() && r < (height - 70) / 18; r++) {
                graphics.drawString(String.valueOf(item.getData().get(r)), x, 70 + r * 18);
            }
        }
    }

    private static double max(List<JQuickSeries> series) {
        double max = 0D;
        for (JQuickSeries item : series) {
            for (Object value : item.getData()) {
                max = Math.max(max, number(value));
            }
        }
        return max;
    }

    private static int length(List<JQuickSeries> series) {
        int max = 0;
        for (JQuickSeries item : series) {
            max = Math.max(max, item.getData().size());
        }
        return max;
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

    private static Color color(String value, Color fallback) {
        if (value == null) {
            return fallback;
        }
        String text = value.trim();
        try {
            if (text.startsWith("#")) {
                if (text.length() == 7) {
                    return new Color(Integer.parseInt(text.substring(1), 16));
                }
                if (text.length() == 4) {
                    int r = Integer.parseInt(text.substring(1, 2), 16);
                    int g = Integer.parseInt(text.substring(2, 3), 16);
                    int b = Integer.parseInt(text.substring(3, 4), 16);
                    return new Color(r * 17, g * 17, b * 17);
                }
            }
        } catch (NumberFormatException ignored) {
            return fallback;
        }
        return fallback;
    }
}
