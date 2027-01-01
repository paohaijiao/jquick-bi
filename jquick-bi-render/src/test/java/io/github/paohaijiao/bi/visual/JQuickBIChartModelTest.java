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
import io.github.paohaijiao.bi.visual.model.JQuickBIChartBuilder;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIChartModelTest {

    @Test
    void builderCreatesChartWithNestedParts() {
        JQuickChart chart = JQuickBIChartBuilder.chart()
                .id("chart-1")
                .title("销售趋势")
                .type(JQuickChartType.LINE)
                .size(800, 400)
                .theme("dark")
                .axis(JQuickBIChartBuilder.axis("month", "category", "bottom", null))
                .series(JQuickBIChartBuilder.series("amount", "line", "", "#2563eb",
                        Arrays.<Object>asList(12, 18, 25)))
                .legend(JQuickBIChartBuilder.legend(true, "bottom", "horizontal"))
                .tooltip(JQuickBIChartBuilder.tooltip(true, "axis", "{value}"))
                .dataLabel(JQuickBIChartBuilder.dataLabel(true, "top", "{value}"))
                .option("dpi", 192)
                .build();

        assertEquals(JQuickChartType.LINE, chart.getType());
        assertEquals(800, chart.getWidth());
        assertEquals(1, chart.getAxes().size());
        assertEquals(1, chart.getSeries().size());
        assertNotNull(chart.getLegend());
        assertNotNull(chart.getTooltip());
        assertNotNull(chart.getDataLabel());
        assertEquals(192, chart.getOptions().get("dpi"));
    }

    @Test
    void everyChartTypeSupportsJsonRoundTrip() {
        for (JQuickChartType type : JQuickChartType.values()) {
            JQuickChart chart = JQuickBIChartBuilder.chart()
                    .id("chart-" + type.name())
                    .title(type.name())
                    .type(type)
                    .size(640, 360)
                    .theme("light")
                    .series(JQuickBIChartBuilder.series("s1", type.name().toLowerCase(), "",
                            "#2563eb", Arrays.<Object>asList(1, 2, 3)))
                    .option("trace", JQuickBITestSupport.map("source", "test"))
                    .build();

            String json = JQuickBIChartBuilder.toJson(chart);
            assertTrue(json.contains(type.name()));
            JQuickChart restored = JQuickBIChartBuilder.fromJson(json);
            assertEquals(type, restored.getType());
            assertEquals(chart.getId(), restored.getId());
            assertEquals(1, restored.getSeries().size());
        }
    }
}
