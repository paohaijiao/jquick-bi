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
package io.github.paohaijiao.bi.core.chart.spi;

import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartFactory;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 图表类型 SPI 扩展机制测试：注解扫描、元信息、工厂创建与序列化。 */
class JQuickChartSpiTest {

    private static final String EXT_TYPE = "coolcyantechpolarareatwo-activity-radar";

    @BeforeEach
    void resetCache() {
        JQuickChartSpiLoader.refresh();
    }

    @Test
    void annotationIsDiscoveredByScanner() {
        assertTrue(JQuickChartSpiLoader.contains(EXT_TYPE));
        JQuickChartTypeMeta meta = JQuickChartSpiLoader.resolve(EXT_TYPE);
        assertNotNull(meta);
        assertEquals("CoolCyanTechPolarAreaTwoActivityRadar", meta.getName());
        assertEquals(2044, meta.getOrder());
        assertEquals("two ACTIVITY：六指标雷达蛛网，当期/上期双序列", meta.getDescription());
        assertEquals(CoolCyanTechPolarAreaTwoActivityRadar.class, meta.getSource());
    }

    @Test
    void resolveIsCaseInsensitiveAndNameAware() {
        assertNotNull(JQuickChartSpiLoader.resolve(EXT_TYPE.toUpperCase()));
        assertNotNull(JQuickChartSpiLoader.resolve("  " + EXT_TYPE + "  "));
        assertNotNull(JQuickChartSpiLoader.resolve("CoolCyanTechPolarAreaTwoActivityRadar"));
    }

    @Test
    void builtinEnumIsResolvedAsBuiltinMeta() {
        JQuickChartTypeMeta meta = JQuickChartFactory.resolve("BAR");
        assertNotNull(meta);
        assertEquals("BAR", meta.getName());
        assertEquals("BAR", meta.getType());
        assertNull(meta.getSource());
        assertTrue(JQuickChartFactory.supports("line"));
        assertFalse(JQuickChartFactory.supports("not-a-chart"));
    }

    @Test
    void factoryCreatesExtensionChartWithTypeKey() {
        JQuickChart chart = JQuickChartFactory.create(EXT_TYPE);
        assertNotNull(chart.getId());
        assertNull(chart.getType());
        assertEquals(EXT_TYPE, chart.getTypeKey());
        assertEquals(EXT_TYPE, chart.getEffectiveType());
    }

    @Test
    void factoryCreatesBuiltinChartWithEnum() {
        JQuickChart chart = JQuickChartFactory.create("bar");
        assertNotNull(chart.getId());
        assertEquals(JQuickChartType.BAR, chart.getType());
        assertNull(chart.getTypeKey());
        assertEquals("BAR", chart.getEffectiveType());
    }

    @Test
    void factoryRejectsUnknownType() {
        JQuickBIException error = assertThrows(JQuickBIException.class, () -> JQuickChartFactory.create("unknown-type"));
        assertEquals(JQuickErrorCode.PARAM_INVALID, error.getErrorCode());
        assertTrue(error.getMessage().contains("未注册的图表类型: unknown-type"));
    }

    @Test
    void factoryAssignsDistinctIdsAndRejectsNullEnum() {
        JQuickChart first = JQuickChartFactory.create(JQuickChartType.LINE);
        JQuickChart second = JQuickChartFactory.create("line");
        assertEquals(first.getId(), UUID.fromString(first.getId()).toString());
        assertNotEquals(first.getId(), second.getId());
        assertEquals(JQuickChartType.LINE, second.getType());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> JQuickChartFactory.create((JQuickChartType) null))
                        .getErrorCode());
    }

    @Test
    void resolveAndSupportsTreatBlankAsUnknown() {
        assertNull(JQuickChartFactory.resolve(null));
        assertNull(JQuickChartFactory.resolve("  "));
        assertFalse(JQuickChartFactory.supports(null));
        assertFalse(JQuickChartFactory.supports(""));
    }

    @Test
    void typeKeyCannotBeBlank() {
        JQuickChart chart = new JQuickChart();
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> chart.setTypeKey("  ")).getErrorCode());
    }

    @Test
    void typesContainBothBuiltinAndExtension() {
        List<JQuickChartTypeMeta> types = JQuickChartFactory.types();
        assertTrue(types.size() >= JQuickChartType.values().length + 1);
        assertTrue(types.stream().anyMatch(m -> EXT_TYPE.equals(m.getType())));
        for (int i = 0; i < JQuickChartType.values().length; i++) {
            JQuickChartTypeMeta builtin = types.get(i);
            assertEquals(JQuickChartType.values()[i].name(), builtin.getType());
            assertEquals(-1, builtin.getOrder());
            assertNull(builtin.getSource());
            assertEquals("内置图表类型", builtin.getDescription());
        }
        assertThrows(UnsupportedOperationException.class, () -> types.add(JQuickChartTypeMeta.ofBuiltin(JQuickChartType.LINE)));
    }

    @Test
    void extensionTypeSurvivesJsonRoundTrip() {
        JQuickChart chart = JQuickChartFactory.create(EXT_TYPE);
        chart.setTitle("双序列雷达");
        chart.setWidth(800);
        chart.setHeight(600);
        String json = JQuickJsonUtils.toJson(chart);
        assertTrue(json.contains(EXT_TYPE));
        JQuickChart restored = JQuickJsonUtils.fromJson(json, JQuickChart.class);
        assertEquals(EXT_TYPE, restored.getTypeKey());
        assertEquals(EXT_TYPE, restored.getEffectiveType());
        assertEquals("双序列雷达", restored.getTitle());
    }
}
