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
package io.github.paohaijiao.bi.data;

import io.github.paohaijiao.bi.core.layout.JQuickLayout;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.layout.JQuickRect;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.data.layout.JQuickBIAbsoluteLayout;
import io.github.paohaijiao.bi.data.layout.JQuickBIFlowLayout;
import io.github.paohaijiao.bi.data.layout.JQuickBIGridLayout;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 三类布局策略与 SPI 注册测试。
 */
class JQuickBILayoutTest {

    @Test
    void absoluteLayoutDetectsOverlapAndOutOfBounds() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas(200, 200);
        JQuickBICanvasElement first = JQuickBITestSupport.element("a", 0, 0, 50, 50);
        JQuickBICanvasElement overlapping = JQuickBITestSupport.element("b", 40, 40, 50, 50);
        JQuickBICanvasElement outOfBounds = JQuickBITestSupport.element("c", 180, 180, 50, 50);
        canvas.addElement(first);
        canvas.addElement(overlapping);

        JQuickBIAbsoluteLayout layout = new JQuickBIAbsoluteLayout();
        assertFalse(layout.validatePlacement(overlapping, canvas));
        assertFalse(layout.validatePlacement(outOfBounds, canvas));
        assertEquals(new JQuickRect(0, 0, 50, 50), layout.calculateBounds(first));
        assertEquals(2, layout.calculateOccupancy(canvas).size());
    }

    @Test
    void absoluteLayoutTreatsTouchingEdgesAsNonOverlap() {
        JQuickBIAbsoluteLayout layout = new JQuickBIAbsoluteLayout();
        assertFalse(layout.overlaps(new JQuickRect(0, 0, 10, 10), new JQuickRect(10, 0, 10, 10)));
        assertTrue(layout.overlaps(new JQuickRect(0, 0, 10, 10), new JQuickRect(5, 5, 10, 10)));
    }

    @Test
    void gridLayoutSnapsCoordinatesAndSizes() {
        JQuickBIGridLayout layout = new JQuickBIGridLayout(10, 12);
        assertEquals(10, layout.snapToGrid(13));
        assertEquals(20, layout.snapToGrid(18));

        JQuickBICanvasElement element = JQuickBITestSupport.element("a", 13, 17, 12, 12);
        assertEquals(new JQuickRect(10, 20, 20, 20), layout.calculateBounds(element));

        JQuickBICanvas canvas = JQuickBITestSupport.canvas(100, 100);
        assertTrue(layout.validatePlacement(JQuickBITestSupport.element("b", 0, 0, 20, 20), canvas));
    }

    @Test
    void flowLayoutWrapsAtCanvasWidth() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas(100, 100);
        JQuickBICanvasElement first = JQuickBITestSupport.element("a", 0, 0, 60, 20);
        JQuickBICanvasElement second = JQuickBITestSupport.element("b", 0, 0, 60, 20);
        second.setzIndex(1);
        canvas.addElement(first);
        canvas.addElement(second);

        List<JQuickRect> occupancy = new JQuickBIFlowLayout().calculateOccupancy(canvas);
        assertEquals(2, occupancy.size());
        assertEquals(new JQuickRect(0, 0, 60, 20), occupancy.get(0));
        assertEquals(new JQuickRect(0, 20, 60, 20), occupancy.get(1));
    }

    @Test
    void layoutStrategiesAreDiscoverableThroughSpi() {
        List<JQuickLayout> layouts = JQuickSpiRegistry.all(JQuickLayout.class);
        assertEquals(3, layouts.size());
        assertTrue(JQuickSpiRegistry.highest(JQuickLayout.class).get() instanceof JQuickBIAbsoluteLayout);
        assertEquals(1, JQuickSpiRegistry.filtered(JQuickLayout.class,
                layout -> layout.getType() == JQuickLayoutType.GRID).size());
        assertEquals(1, JQuickSpiRegistry.filtered(JQuickLayout.class,
                layout -> layout.getType() == JQuickLayoutType.FLOW).size());
    }
}
