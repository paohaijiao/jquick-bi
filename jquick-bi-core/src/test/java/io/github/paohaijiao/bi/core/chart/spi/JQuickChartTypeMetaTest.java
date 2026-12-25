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
package io.github.paohaijiao.bi.core.chart.spi;

import io.github.paohaijiao.bi.core.chart.example.chart.ExternalWidgetSpi;
import io.github.paohaijiao.bi.core.chart.example.shadow.ShadowBarSpi;
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartFactory;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.chart.spi.fixtures.EarlyGlyphSpi;
import io.github.paohaijiao.bi.core.chart.spi.fixtures.LateGlyphSpi;
import io.github.paohaijiao.bi.core.chart.spi.fixtures.UnnamedGlyphSpi;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 图表类型元信息与 SPI 加载规则测试。
 *
 */
class JQuickChartTypeMetaTest {

    private static final String SCAN_PACKAGES_PROPERTY = "jquick.bi.chart.spi.packages";

    private String originalPackages;

    @BeforeEach
    void captureScanPackages() {
        originalPackages = System.getProperty(SCAN_PACKAGES_PROPERTY);
        JQuickChartSpiLoader.refresh();
    }

    @AfterEach
    void restoreScanPackages() {
        if (originalPackages == null) {
            System.clearProperty(SCAN_PACKAGES_PROPERTY);
        } else {
            System.setProperty(SCAN_PACKAGES_PROPERTY, originalPackages);
        }
        JQuickChartSpiLoader.refresh();
    }

    @Test
    void builtinMetaDescribesDesignerPaletteAndSortsBeforeExtensions() {
        JQuickChartTypeMeta bar = JQuickChartTypeMeta.ofBuiltin(JQuickChartType.BAR);
        assertEquals("BAR", bar.getName());
        assertEquals("BAR", bar.getType());
        assertEquals(-1, bar.getOrder());
        assertEquals("内置图表类型", bar.getDescription());
        assertNull(bar.getSource());
        assertEquals(bar, JQuickChartTypeMeta.ofBuiltin(JQuickChartType.BAR));
        assertEquals(bar.hashCode(), JQuickChartTypeMeta.ofBuiltin(JQuickChartType.BAR).hashCode());
        assertNotEquals(bar, JQuickChartTypeMeta.ofBuiltin(JQuickChartType.LINE));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickChartTypeMeta.ofBuiltin(null)).getErrorCode());
    }

    @Test
    void spiMetaRequiresTypeAndFallsBackToTypeWhenNameBlank() {
        JQuickSpi unnamedAnnotation = UnnamedGlyphSpi.class.getAnnotation(JQuickSpi.class);
        JQuickChartTypeMeta meta = JQuickChartTypeMeta.of(unnamedAnnotation, UnnamedGlyphSpi.class);
        assertEquals("unnamed-extension", meta.getName());
        assertEquals("unnamed-extension", meta.getType());
        assertEquals(5, meta.getOrder());
        assertEquals("未命名扩展", meta.getDescription());
        assertSame(UnnamedGlyphSpi.class, meta.getSource());
        JQuickSpi trimmed = annotation("  MyChart  ", "  my-chart  ", 7, null);
        JQuickChartTypeMeta trimmedMeta = JQuickChartTypeMeta.of(trimmed, EarlyGlyphSpi.class);
        assertEquals("MyChart", trimmedMeta.getName());
        assertEquals("my-chart", trimmedMeta.getType());
        assertEquals("", trimmedMeta.getDescription());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
        assertThrows(JQuickBIException.class, () -> JQuickChartTypeMeta.of(null, EarlyGlyphSpi.class)).getErrorCode());
        JQuickSpi blankType = annotation("Nameless", "  \t ", 1, "");
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickChartTypeMeta.of(blankType, EarlyGlyphSpi.class)).getErrorCode());
    }

    @Test
    void lowerOrderWinsWhenTwoExtensionsDeclareSameType() {
        JQuickChartSpiLoader.refresh();
        JQuickChartTypeMeta winner = JQuickChartSpiLoader.resolve("priority-glyph");
        assertNotNull(winner);
        assertEquals("EarlyGlyph", winner.getName());
        assertEquals(10, winner.getOrder());
        assertSame(EarlyGlyphSpi.class, winner.getSource());

        assertEquals(winner, JQuickChartSpiLoader.resolve("  PRIORITY-GLYPH  "));
        assertEquals(winner, JQuickChartSpiLoader.resolve("EarlyGlyph"));
        assertTrue(JQuickChartSpiLoader.contains("priority-glyph"));

        JQuickChartTypeMeta nameOnly = JQuickChartSpiLoader.resolve("LateGlyph");
        assertNotNull(nameOnly);
        assertSame(LateGlyphSpi.class, nameOnly.getSource());

        assertNull(JQuickChartSpiLoader.resolve("ignored-abstract"));
        assertNull(JQuickChartSpiLoader.resolve(null));
        assertFalse(JQuickChartSpiLoader.contains("not-registered"));
        assertThrows(UnsupportedOperationException.class,
                () -> JQuickChartSpiLoader.mapping().put("manual", winner));
    }

    @Test
    void extensionsAreOrderedByOrderAscending() {
        JQuickChartSpiLoader.refresh();
        List<JQuickChartTypeMeta> all = JQuickChartSpiLoader.all();
        int unnamed = indexOf(all, "unnamed-extension");
        int early = indexOf(all, "priority-glyph");
        int exampleRadar = indexOf(all, "coolcyantechpolarareatwo-activity-radar");
        assertTrue(unnamed >= 0 && early >= 0 && exampleRadar >= 0);
        assertTrue(unnamed < early);
        assertTrue(early < exampleRadar);
    }

    @Test
    void extraScanPackagePropertyBringsThirdPartyTypesIntoCatalog() {
        JQuickChartSpiLoader.refresh();
        assertNull(JQuickChartSpiLoader.resolve("external-widget"));

        System.setProperty(SCAN_PACKAGES_PROPERTY, "io/github/paohaijiao/bi/core/chart/example/chart");
        JQuickChartSpiLoader.refresh();
        JQuickChartTypeMeta meta = JQuickChartSpiLoader.resolve("external-widget");
        assertNotNull(meta);
        assertEquals("ExternalWidget", meta.getName());
        assertEquals("额外扫描包中的扩展图表", meta.getDescription());
        assertSame(ExternalWidgetSpi.class, meta.getSource());
        assertNotNull(JQuickChartFactory.create("external-widget").getTypeKey());
    }

    @Test
    void builtinTypeCannotBeShadowedBySpiExtension() {
        System.setProperty(SCAN_PACKAGES_PROPERTY, "com.example.jquickbi.shadow");
        JQuickChartSpiLoader.refresh();
        assertTrue(JQuickChartSpiLoader.contains("BAR"));

        JQuickChartTypeMeta builtin = JQuickChartFactory.resolve("BAR");
        assertNotNull(builtin);
        assertNull(builtin.getSource());
        assertEquals(-1, builtin.getOrder());
        assertSame(ShadowBarSpi.class, JQuickChartSpiLoader.resolve("BAR").getSource());

        JQuickChart chart = JQuickChartFactory.create("BAR");
        assertEquals(JQuickChartType.BAR, chart.getType());
        assertNull(chart.getTypeKey());
        assertEquals("BAR", chart.getEffectiveType());
    }

    private static int indexOf(List<JQuickChartTypeMeta> metas, String type) {
        for (int i = 0; i < metas.size(); i++) {
            if (type.equals(metas.get(i).getType())) {
                return i;
            }
        }
        return -1;
    }

    private static JQuickSpi annotation(final String name, final String type,
                                        final int order, final String description) {
        return (JQuickSpi) Proxy.newProxyInstance(JQuickSpi.class.getClassLoader(),
                new Class<?>[]{JQuickSpi.class}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        switch (method.getName()) {
                            case "name":
                                return name;
                            case "type":
                                return type;
                            case "order":
                                return order;
                            case "description":
                                return description;
                            default:
                                return null;
                        }
                    }
                });
    }
}
