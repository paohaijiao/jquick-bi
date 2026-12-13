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
package io.github.paohaijiao.bi.core.layout;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.layout.support.JQuickTestCanvas;
import io.github.paohaijiao.bi.core.layout.support.JQuickTestCanvasElement;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 布局重叠、吸附与放置校验测试。
 */
class JQuickLayoutContractTest {

    @Test
    void rectIntersectionExcludesTouchingEdges() {
        JQuickRect first = new JQuickRect(0, 0, 10, 10);
        assertFalse(first.intersects(new JQuickRect(10, 0, 10, 10)));
        assertTrue(first.intersects(new JQuickRect(5, 5, 10, 10)));
        assertTrue(first.contains(0, 0));
        assertFalse(first.contains(10, 10));
    }

    @Test
    void rectRejectsNonPositiveDimensions() {
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> new JQuickRect(0, 0, 0, 10)).getErrorCode());
    }

    @Test
    void absoluteLayoutCalculatesBoundsAndValidatesPlacement() {
        JQuickLayout layout = new AbsoluteLayout();
        JQuickTestCanvas canvas = new JQuickTestCanvas("canvas", 500, 500);
        JQuickCanvasElement first = new JQuickTestCanvasElement("first", JQuickElementType.TEXT, 20, 30, 100, 50);
        canvas.addElement(first);

        assertEquals(new JQuickRect(20, 30, 100, 50), layout.calculateBounds(first));
        assertTrue(layout.validatePlacement(
                new JQuickTestCanvasElement("second", JQuickElementType.TEXT, 200, 200, 60, 60), canvas));
        assertFalse(layout.validatePlacement(
                new JQuickTestCanvasElement("third", JQuickElementType.TEXT, 50, 40, 60, 60), canvas));
        assertFalse(layout.validatePlacement(
                new JQuickTestCanvasElement("fourth", JQuickElementType.TEXT, 480, 480, 60, 60), canvas));
        assertEquals(1, layout.calculateOccupancy(canvas).size());
    }

    @Test
    void defaultSnapKeepsCoordinateAndGridSnapRoundsToStep() {
        JQuickLayout absolute = new AbsoluteLayout();
        JQuickLayout grid = new GridLayout();
        assertEquals(13, absolute.snapToGrid(13));
        assertEquals(10, grid.snapToGrid(13));
        assertEquals(20, grid.snapToGrid(15));
        assertEquals(ABSOLUTE_TYPE, absolute.getType());
        assertEquals(JQuickLayoutType.GRID, grid.getType());
    }

    @Test
    void defaultOverlapCheckDelegatesToRectGeometry() {
        JQuickLayout layout = new AbsoluteLayout();
        assertFalse(layout.overlaps(new JQuickRect(0, 0, 10, 10), new JQuickRect(10, 0, 5, 5)));
        assertTrue(layout.overlaps(new JQuickRect(0, 0, 10, 10), new JQuickRect(9, 9, 5, 5)));
        assertFalse(layout.overlaps(null, new JQuickRect(0, 0, 5, 5)));
    }

    @Test
    void rectUnionCoversBothAreas() {
        JQuickRect union = new JQuickRect(0, 0, 10, 10).union(new JQuickRect(20, 5, 10, 10));
        assertEquals(new JQuickRect(0, 0, 30, 15), union);
    }

    private static final JQuickLayoutType ABSOLUTE_TYPE = JQuickLayoutType.ABSOLUTE;

    private static class AbsoluteLayout implements JQuickLayout {

        @Override
        public String getId() {
            return "absolute";
        }

        @Override
        public JQuickLayoutType getType() {
            return ABSOLUTE_TYPE;
        }

        @Override
        public JQuickRect calculateBounds(JQuickCanvasElement element) {
            return new JQuickRect(element.getX(), element.getY(), element.getWidth(), element.getHeight());
        }

        public boolean validatePlacement(JQuickCanvasElement element, JQuickTestCanvas canvas) {
            JQuickRect candidate = calculateBounds(element);
            if (candidate.getX() + candidate.getWidth() > canvas.getWidth()
                    || candidate.getY() + candidate.getHeight() > canvas.getHeight()) {
                return false;
            }
            for (JQuickCanvasElement existing : canvas.getElements()) {
                if (overlaps(candidate, calculateBounds(existing))) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean validatePlacement(JQuickCanvasElement element, io.github.paohaijiao.bi.core.canvas.JQuickCanvas canvas) {
            return validatePlacement(element, (JQuickTestCanvas) canvas);
        }

        @Override
        public List<JQuickRect> calculateOccupancy(io.github.paohaijiao.bi.core.canvas.JQuickCanvas canvas) {
            List<JQuickRect> result = new ArrayList<JQuickRect>();
            for (JQuickCanvasElement element : canvas.getElements()) {
                result.add(calculateBounds(element));
            }
            return result;
        }
    }

    private static class GridLayout extends AbsoluteLayout {

        @Override
        public String getId() {
            return "grid";
        }

        @Override
        public JQuickLayoutType getType() {
            return JQuickLayoutType.GRID;
        }

        @Override
        public int snapToGrid(int value) {
            return (int) (Math.round(value / 10.0) * 10);
        }
    }
}
