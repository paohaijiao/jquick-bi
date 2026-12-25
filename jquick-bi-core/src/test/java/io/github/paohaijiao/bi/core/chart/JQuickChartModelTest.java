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
package io.github.paohaijiao.bi.core.chart;

import io.github.paohaijiao.bi.core.chart.config.JQuickAxis;
import io.github.paohaijiao.bi.core.chart.config.JQuickDataLabel;
import io.github.paohaijiao.bi.core.chart.config.JQuickLegend;
import io.github.paohaijiao.bi.core.chart.config.JQuickSeries;
import io.github.paohaijiao.bi.core.chart.config.JQuickTooltip;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 图表模型业务契约测试。
 */
class JQuickChartModelTest {

    @Test
    void builtinTypesAreFixedDesignerPalette() {
        assertArrayEquals(new JQuickChartType[]{
                JQuickChartType.LINE,
                JQuickChartType.BAR,
                JQuickChartType.PIE,
                JQuickChartType.SCATTER,
                JQuickChartType.HEATMAP,
                JQuickChartType.GAUGE,
                JQuickChartType.TABLE
        }, JQuickChartType.values());
    }

    @Test
    void builtinChartHasIdentityAndExplicitRenderSize() {
        JQuickChart chart = JQuickChartFactory.create(JQuickChartType.BAR);
        assertEquals(chart.getId(), UUID.fromString(chart.getId()).toString());
        assertEquals(JQuickChartType.BAR, chart.getType());
        assertNull(chart.getTypeKey());
        assertEquals("BAR", chart.getEffectiveType());
        assertTrue(chart.getAxes().isEmpty());
        assertTrue(chart.getSeries().isEmpty());
        assertTrue(chart.getOptions().isEmpty());
        assertNull(chart.getLegend());
        assertNull(chart.getTooltip());
        assertNull(chart.getDataLabel());

        chart.setTitle("月度销售额");
        chart.setWidth(800);
        chart.setHeight(600);
        chart.setTheme("light");
        assertEquals("月度销售额", chart.getTitle());
        assertEquals(800, chart.getWidth());
        assertEquals(600, chart.getHeight());
        assertEquals("light", chart.getTheme());
    }

    @Test
    void extensionTypeKeyWinsWhenBothTypeAndTypeKeyArePresent() {
        JQuickChart chart = JQuickChartFactory.create(JQuickChartType.PIE);
        chart.setTypeKey("  coolcyantechpolarareatwo-activity-radar  ");

        assertEquals(JQuickChartType.PIE, chart.getType());
        assertEquals("coolcyantechpolarareatwo-activity-radar", chart.getTypeKey());
        assertEquals(chart.getTypeKey(), chart.getEffectiveType());
    }

    @Test
    void chartRejectsMissingTypeAndBlankTypeKey() {
        JQuickBIException nullType = assertThrows(JQuickBIException.class,
                () -> new JQuickChart().setType(null));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, nullType.getErrorCode());
        assertTrue(nullType.getMessage().contains("图表类型不能为 null"));

        for (String blank : new String[]{null, "", "  \t "}) {
            JQuickBIException blankKey = assertThrows(JQuickBIException.class,
                    () -> new JQuickChart().setTypeKey(blank));
            assertEquals(JQuickErrorCode.PARAM_REQUIRED, blankKey.getErrorCode());
            assertTrue(blankKey.getMessage().contains("扩展类型标识不能为空"));
        }
    }

    @Test
    void chartRejectsNonPositiveRenderDimensions() {
        JQuickChart chart = new JQuickChart();
        for (int invalid : new int[]{0, -1}) {
            JQuickBIException widthError = assertThrows(JQuickBIException.class,
                    () -> chart.setWidth(invalid));
            assertEquals(JQuickErrorCode.PARAM_INVALID, widthError.getErrorCode());
            assertTrue(widthError.getMessage().contains("图表宽度必须大于 0"));

            JQuickBIException heightError = assertThrows(JQuickBIException.class,
                    () -> chart.setHeight(invalid));
            assertEquals(JQuickErrorCode.PARAM_INVALID, heightError.getErrorCode());
            assertTrue(heightError.getMessage().contains("图表高度必须大于 0"));
        }
    }

    @Test
    void chartCollectionsAreCopiedOnAssignmentAndExposedReadOnly() {
        JQuickChart chart = new JQuickChart();
        JQuickAxis xAxis = new JQuickAxis();
        xAxis.setName("月份");
        List<JQuickAxis> axes = new ArrayList<JQuickAxis>();
        axes.add(xAxis);
        chart.setAxes(axes);
        axes.clear();
        assertEquals(1, chart.getAxes().size());
        assertSame(xAxis, chart.getAxes().get(0));
        assertThrows(UnsupportedOperationException.class, () -> chart.getAxes().add(new JQuickAxis()));

        JQuickSeries series = new JQuickSeries();
        series.setName("当期");
        List<JQuickSeries> seriesList = new ArrayList<JQuickSeries>();
        seriesList.add(series);
        chart.setSeries(seriesList);
        seriesList.clear();
        assertEquals(1, chart.getSeries().size());
        assertSame(series, chart.getSeries().get(0));
        assertThrows(UnsupportedOperationException.class, () -> chart.getSeries().add(new JQuickSeries()));

        Map<String, Object> options = new LinkedHashMap<String, Object>();
        options.put("stack", false);
        chart.setOptions(options);
        options.put("outside", true);
        assertEquals(1, chart.getOptions().size());
        assertEquals(Boolean.FALSE, chart.getOptions().get("stack"));
        assertThrows(UnsupportedOperationException.class, () -> chart.getOptions().put("k", "v"));

        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> chart.setAxes(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> chart.setSeries(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> chart.setOptions(null)).getErrorCode());
    }

    @Test
    void visualComponentsFollowDefaultVisibilityAndCarryRenderSettings() {
        JQuickAxis axis = new JQuickAxis();
        assertTrue(axis.isVisible());
        axis.setName("销售额");
        axis.setType("value");
        axis.setPosition("left");
        axis.setFormat("#,##0.00");
        assertEquals("销售额", axis.getName());
        assertEquals("value", axis.getType());
        assertEquals("left", axis.getPosition());
        assertEquals("#,##0.00", axis.getFormat());

        JQuickLegend legend = new JQuickLegend();
        assertTrue(legend.isVisible());
        legend.setPosition("top");
        legend.setOrientation("horizontal");
        assertEquals("top", legend.getPosition());
        assertEquals("horizontal", legend.getOrientation());

        JQuickTooltip tooltip = new JQuickTooltip();
        assertTrue(tooltip.isVisible());
        tooltip.setTrigger("axis");
        tooltip.setFormat("#,##0.00");
        assertEquals("axis", tooltip.getTrigger());
        assertEquals("#,##0.00", tooltip.getFormat());

        JQuickDataLabel dataLabel = new JQuickDataLabel();
        assertFalse(dataLabel.isVisible());
        dataLabel.setVisible(true);
        dataLabel.setPosition("top");
        dataLabel.setFormat("#,##0");
        assertTrue(dataLabel.isVisible());
        assertEquals("top", dataLabel.getPosition());
        assertEquals("#,##0", dataLabel.getFormat());
    }

    @Test
    void axisBindsSemanticFieldMetadataForDataBinding() {
        JQuickFieldMeta field = new JQuickFieldMeta("sales_amount", "销售额", JQuickDataType.DECIMAL, false);
        JQuickAxis axis = new JQuickAxis();
        axis.setName("销售额");
        axis.setField(field);

        assertSame(field, axis.getField());
        assertEquals("sales_amount", axis.getField().getName());
        assertEquals("销售额", axis.getField().getLabel());
        assertEquals(JQuickDataType.DECIMAL, axis.getField().getDataType());
        assertFalse(axis.getField().isNullable());
    }

    @Test
    void seriesDefendsItsDataSnapshotAndRejectsNull() {
        JQuickSeries current = new JQuickSeries();
        current.setName("当期");
        current.setType("bar");
        current.setGroup("2026");
        current.setColor("#2F80ED");

        List<Object> values = new ArrayList<Object>(Arrays.<Object>asList(120000, 150000, 180000));
        current.setData(values);
        values.set(0, 0);
        assertEquals(120000, current.getData().get(0));
        assertEquals(3, current.getData().size());
        assertThrows(UnsupportedOperationException.class, () -> current.getData().add(999));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> current.setData(null));
        assertTrue(error.getMessage().contains("序列数据不能为 null"));
        assertEquals("当期", current.getName());
        assertEquals("2026", current.getGroup());
        assertEquals("#2F80ED", current.getColor());
    }

    @Test
    void completeDashboardChartRoundTripsThroughJson() {
        JQuickChart chart = JQuickChartFactory.create(JQuickChartType.BAR);
        chart.setTitle("2026 月度销售额");
        chart.setWidth(800);
        chart.setHeight(600);
        chart.setTheme("light");

        JQuickAxis monthAxis = new JQuickAxis();
        monthAxis.setName("月份");
        monthAxis.setType("category");
        monthAxis.setPosition("bottom");
        monthAxis.setField(new JQuickFieldMeta("month", "月份", JQuickDataType.STRING, false));

        JQuickAxis amountAxis = new JQuickAxis();
        amountAxis.setName("销售额");
        amountAxis.setType("value");
        amountAxis.setPosition("left");
        amountAxis.setFormat("#,##0.00");
        amountAxis.setField(new JQuickFieldMeta("sales_amount", "销售额", JQuickDataType.DECIMAL, false));
        chart.setAxes(Arrays.asList(monthAxis, amountAxis));

        JQuickSeries current = new JQuickSeries();
        current.setName("当期");
        current.setType("bar");
        current.setGroup("2026");
        current.setColor("#2F80ED");
        current.setData(Arrays.<Object>asList(120000, 150000, 180000));

        JQuickSeries previous = new JQuickSeries();
        previous.setName("上期");
        previous.setType("bar");
        previous.setGroup("2025");
        previous.setColor("#BDBDBD");
        previous.setData(Arrays.<Object>asList(100000, 130000, 140000));
        chart.setSeries(Arrays.asList(current, previous));

        JQuickLegend legend = new JQuickLegend();
        legend.setPosition("top");
        legend.setOrientation("horizontal");
        chart.setLegend(legend);

        JQuickTooltip tooltip = new JQuickTooltip();
        tooltip.setTrigger("axis");
        tooltip.setFormat("#,##0.00");
        chart.setTooltip(tooltip);

        JQuickDataLabel dataLabel = new JQuickDataLabel();
        dataLabel.setVisible(true);
        dataLabel.setPosition("top");
        dataLabel.setFormat("#,##0");
        chart.setDataLabel(dataLabel);

        Map<String, Object> options = new LinkedHashMap<String, Object>();
        options.put("stack", false);
        options.put("showGrid", true);
        options.put("barWidth", 24);
        chart.setOptions(options);

        JQuickChart restored = JQuickJsonUtils.fromJson(JQuickJsonUtils.toJson(chart), JQuickChart.class);
        assertNotNull(restored);
        assertEquals(chart.getId(), restored.getId());
        assertEquals("2026 月度销售额", restored.getTitle());
        assertEquals(JQuickChartType.BAR, restored.getType());
        assertEquals("BAR", restored.getEffectiveType());
        assertEquals(800, restored.getWidth());
        assertEquals(600, restored.getHeight());
        assertEquals("light", restored.getTheme());

        assertEquals(2, restored.getAxes().size());
        assertEquals("月份", restored.getAxes().get(0).getName());
        assertEquals("month", restored.getAxes().get(0).getField().getName());
        assertEquals(JQuickDataType.STRING, restored.getAxes().get(0).getField().getDataType());
        assertEquals("#,##0.00", restored.getAxes().get(1).getFormat());
        assertEquals(JQuickDataType.DECIMAL, restored.getAxes().get(1).getField().getDataType());

        assertEquals(2, restored.getSeries().size());
        assertEquals("当期", restored.getSeries().get(0).getName());
        assertEquals("#2F80ED", restored.getSeries().get(0).getColor());
        assertEquals(120000L, ((Number) restored.getSeries().get(0).getData().get(0)).longValue());
        assertEquals("上期", restored.getSeries().get(1).getName());
        assertEquals(140000L, ((Number) restored.getSeries().get(1).getData().get(2)).longValue());

        assertTrue(restored.getLegend().isVisible());
        assertEquals("top", restored.getLegend().getPosition());
        assertEquals("horizontal", restored.getLegend().getOrientation());
        assertEquals("axis", restored.getTooltip().getTrigger());
        assertTrue(restored.getDataLabel().isVisible());
        assertEquals("top", restored.getDataLabel().getPosition());
        assertEquals(Boolean.FALSE, restored.getOptions().get("stack"));
        assertEquals(Boolean.TRUE, restored.getOptions().get("showGrid"));
        assertEquals(24L, ((Number) restored.getOptions().get("barWidth")).longValue());
    }
}
