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

package io.github.paohaijiao.bi.visual.layout;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/visual/layout 包级业务测试。 */
class LayoutPackageTest {

    /**
     * 校验尺寸计算器应用 DPI 缩放与断点。
     */
    @Test
    void sizerAppliesDpiScaleAndBreakpoint() {
        JQuickBIChartSizer.JQuickBIRenderSize size = JQuickBIChartSizer.resolve(
                JQuickBITestSupport.element("chart-1", 400, 300, null),
                Collections.<String, Object>singletonMap("dpi", 192));
        assertEquals(400, size.getLogicalWidth());
        assertEquals(800, size.getRenderWidth());
        assertEquals(600, size.getRenderHeight());
        assertEquals("small", size.getBreakpoint());
        assertThrows(JQuickBIException.class,
                () -> JQuickBIChartSizer.resolve(null, null));
        assertThrows(JQuickBIException.class,
                () -> JQuickBIChartSizer.resolve(
                        JQuickBITestSupport.element("chart-2", 400, 300, null),
                        Collections.<String, Object>singletonMap("dpi", 0)));
    }
}
