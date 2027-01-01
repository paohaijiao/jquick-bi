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
import io.github.paohaijiao.bi.visual.binding.JQuickBIBindingMapper;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIBindingMapperTest {

    @Test
    void mapsDimensionsMeasuresAndGroups() {
        JQuickChart chart = JQuickBIBindingMapper.map(
                JQuickBITestSupport.element("chart-1", 400, 300,
                        JQuickBITestSupport.map(
                                "chartType", "BAR",
                                "title", "销售图表",
                                "dimensionFields", "region",
                                "measureFields", "amount,profit",
                                "groupField", "channel")),
                JQuickBITestSupport.binding(null),
                JQuickBITestSupport.dataSet());

        assertEquals(JQuickChartType.BAR, chart.getType());
        assertEquals(2, chart.getAxes().size());
        assertEquals(4, chart.getSeries().size());
        assertTrue(chart.getSeries().get(0).getName().contains("amount"));
        assertTrue(chart.getSeries().get(0).getName().contains("online"));
        assertTrue(chart.getSeries().get(2).getName().contains("profit"));
        assertTrue(chart.getSeries().get(1).getData().contains(""));
        @SuppressWarnings("unchecked")
        List<Object> categories = (List<Object>) chart.getOptions().get("categories");
        assertEquals(3, categories.size());
        assertEquals("", categories.get(2));
    }

    @Test
    void supportsMultipleDimensionsAndTableType() {
        JQuickChart multiDimension = JQuickBIBindingMapper.map(null,
                JQuickBITestSupport.binding(JQuickBITestSupport.map(
                        "dimensionFields", "region,channel",
                        "measureFields", "amount")),
                JQuickBITestSupport.dataSet());
        assertEquals("region / channel", multiDimension.getAxes().get(0).getName());
        @SuppressWarnings("unchecked")
        List<Object> categories = (List<Object>) multiDimension.getOptions().get("categories");
        assertEquals("华东 / online", categories.get(0));

        JQuickChart table = JQuickBIBindingMapper.map(null,
                JQuickBITestSupport.binding(JQuickBITestSupport.map("chartType", "TABLE")),
                JQuickBITestSupport.dataSet());
        assertEquals(JQuickChartType.TABLE, table.getType());
        assertTrue(table.getAxes().isEmpty());
        assertTrue(table.getSeries().size() >= 1);
    }

    @Test
    void emptyDataSetReturnsEmptySeries() {
        JQuickChart chart = JQuickBIBindingMapper.map(null, null, null);
        assertTrue(chart.getSeries().isEmpty());
    }
}
