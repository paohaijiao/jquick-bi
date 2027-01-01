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

package io.github.paohaijiao.bi.visual.model;

import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** io/github/paohaijiao/bi/visual/model 包级业务测试。 */
class ModelPackageTest {

    /**
     * 校验构建器构造的对象经 JSON 往返后字段一致。
     */
    @Test
    void builderRoundTripsThroughJson() {
        JQuickChart chart = JQuickBIChartBuilder.chart()
                .id("chart-1")
                .title("销售额")
                .type(JQuickChartType.BAR)
                .size(320, 240)
                .build();
        JQuickChart restored = JQuickBIChartBuilder.fromJson(JQuickBIChartBuilder.toJson(chart));
        assertEquals("chart-1", restored.getId());
        assertEquals("销售额", restored.getTitle());
        assertEquals(JQuickChartType.BAR, restored.getType());
        assertEquals(320, restored.getWidth());
        assertEquals(240, restored.getHeight());
    }
}
