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

import io.github.paohaijiao.bi.visual.layout.JQuickBIChartSizer;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import io.github.paohaijiao.bi.visual.theme.JQuickBITheme;
import io.github.paohaijiao.bi.visual.theme.JQuickBIThemeRegistry;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIThemeAndSizerTest {

    @Test
    void builtInThemesSupportOverrides() {
        JQuickBITheme light = JQuickBIThemeRegistry.builtIn(JQuickBIThemeRegistry.LIGHT);
        JQuickBITheme dark = JQuickBIThemeRegistry.builtIn(JQuickBIThemeRegistry.DARK);
        assertFalse(light.getBackground().equals(dark.getBackground()));
        assertEquals(2, JQuickBIThemeRegistry.supported().size());
        assertFalse(light.isRiseRedFallGreen());

        JQuickBITheme custom = JQuickBIThemeRegistry.resolve("light",
                JQuickBITestSupport.map(
                        "palette", Arrays.asList("#111111", "#222222"),
                        "fontFamily", "monospace",
                        "fontSize", 18,
                        "riseRedFallGreen", true));
        assertEquals(2, custom.getPalette().size());
        assertEquals("#222222", custom.color(5));
        assertEquals("monospace", custom.getFontFamily());
        assertEquals(18, custom.getFontSize());
        assertTrue(custom.isRiseRedFallGreen());
    }

    @Test
    void sizerUsesDpiScaleAndBreakpoints() {
        JQuickBIChartSizer.JQuickBIRenderSize small = JQuickBIChartSizer.resolve(
                JQuickBITestSupport.element("chart-1", 400, 300,
                        JQuickBITestSupport.map("dpi", 192, "scale", 1)),
                JQuickBITestSupport.map("dpi", 192));
        assertEquals(400, small.getLogicalWidth());
        assertEquals(800, small.getRenderWidth());
        assertEquals(600, small.getRenderHeight());
        assertEquals("small", small.getBreakpoint());

        JQuickBIChartSizer.JQuickBIRenderSize large = JQuickBIChartSizer.resolve(
                JQuickBITestSupport.element("chart-2", 1200, 600, null), null);
        assertEquals("large", large.getBreakpoint());
        assertEquals(1200, large.getRenderWidth());
    }
}
