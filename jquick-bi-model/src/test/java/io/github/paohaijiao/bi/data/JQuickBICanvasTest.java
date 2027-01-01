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

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 画布聚合根领域行为测试。
 */
class JQuickBICanvasTest {

    @Test
    void canvasSupportsElementCrudMoveResizeAndEvents() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.drainEvents();

        canvas.addElement(JQuickBITestSupport.element("text-1", 10, 20, 100, 40));
        canvas.addElement(JQuickBITestSupport.element("text-2", 150, 20, 100, 40));
        assertEquals(2, canvas.getElements().size());
        assertNotNull(canvas.getElement("text-1"));

        canvas.moveElement("text-1", 30, 50);
        canvas.resizeElement("text-1", 120, 60);
        JQuickBICanvasElement moved = canvas.getElement("text-1");
        assertEquals(30, moved.getX());
        assertEquals(50, moved.getY());
        assertEquals(120, moved.getWidth());
        assertEquals(60, moved.getHeight());

        JQuickBICanvasElement copy = canvas.duplicateElement("text-1", "text-3");
        assertNotNull(copy);
        assertEquals(3, canvas.getElements().size());

        canvas.removeElement("text-2");
        assertNull(canvas.getElement("text-2"));
        assertEquals(2, canvas.getElements().size());
        assertTrue(canvas.getVersion() >= 6);
        assertTrue(canvas.drainEvents().size() >= 6);
        assertTrue(canvas.drainEvents().isEmpty());
    }

    @Test
    void duplicateElementIdIsRejected() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("text-1", 0, 0, 10, 10));

        assertEquals(JQuickErrorCode.CANVAS_ELEMENT_DUPLICATE,
                assertThrows(JQuickBIException.class,
                        () -> canvas.addElement(JQuickBITestSupport.element("text-1", 20, 20, 10, 10)))
                        .getErrorCode());
    }

    @Test
    void invalidElementSizeIsRejected() {
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBITestSupport.element("bad", 0, 0, 0, 10)).getErrorCode());
    }

    @Test
    void nestingCycleIsRejected() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("a", 0, 0, 100, 100));
        canvas.addElement(JQuickBITestSupport.element("b", 0, 0, 50, 50));
        canvas.setElementParent("a", "b");

        assertEquals(JQuickErrorCode.CANVAS_NESTING_CYCLE,
                assertThrows(JQuickBIException.class,
                        () -> canvas.setElementParent("b", "a")).getErrorCode());
    }

    @Test
    void groupAndUngroupPreserveChildren() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("a", 0, 0, 40, 40));
        canvas.addElement(JQuickBITestSupport.element("b", 50, 0, 40, 40));

        JQuickBICanvasElement group = canvas.group(Arrays.asList("a", "b"), "group-1");
        assertEquals(JQuickElementType.CONTAINER, group.getElementType());
        assertEquals("group-1", canvas.getElement("a").getParentId());
        assertEquals("group-1", canvas.getElement("b").getParentId());

        canvas.ungroup("group-1");
        assertNull(canvas.getElement("a").getParentId());
        assertNull(canvas.getElement("b").getParentId());
        assertNull(canvas.getElement("group-1"));
    }

    @Test
    void versionConflictIsRejected() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        long expected = canvas.getVersion();
        canvas.addElement(JQuickBITestSupport.element("a", 0, 0, 10, 10));

        assertEquals(JQuickErrorCode.EDIT_VERSION_CONFLICT,
                assertThrows(JQuickBIException.class,
                        () -> canvas.checkVersion(expected)).getErrorCode());
    }

    @Test
    void lockedElementRejectsMove() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("a", 0, 0, 10, 10));
        canvas.setElementLocked("a", true);

        assertEquals(JQuickErrorCode.EDIT_COMMAND_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> canvas.moveElement("a", 10, 10)).getErrorCode());
    }
}
