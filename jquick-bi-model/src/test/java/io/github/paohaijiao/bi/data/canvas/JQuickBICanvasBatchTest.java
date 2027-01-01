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
package io.github.paohaijiao.bi.data.canvas;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JQuickBICanvasBatchTest {

    @Test
    void batchAddUpdateAndRemoveKeepParentLinksAndVersion() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBICanvasElement parent = JQuickBITestSupport.element("parent", 0, 0, 400, 400);
        JQuickBICanvasElement child = JQuickBITestSupport.element("child", 10, 10, 100, 100);
        child.setParentId("parent");
        long start = canvas.getVersion();
        canvas.addElements(Arrays.<JQuickCanvasElement>asList(parent, child));
        assertEquals(start + 1, canvas.getVersion());
        assertEquals(1, canvas.childrenOf("parent").size());
        JQuickBICanvasElement movedChild = child.copy("child");
        movedChild.setX(50);
        canvas.updateElements(Collections.<JQuickCanvasElement>singletonList(movedChild));
        assertEquals(50, canvas.getElement("child").getX());
        assertEquals(start + 2, canvas.getVersion());

        canvas.removeElements(Collections.singletonList("parent"));
        assertNull(canvas.getElement("parent"));
        assertNull(canvas.getElement("child").getParentId());
        assertEquals(start + 3, canvas.getVersion());
    }

    @Test
    void failedBatchDoesNotChangeCanvas() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("e1", 0, 0, 10, 10));
        long version = canvas.getVersion();
        assertThrows(JQuickBIException.class, () -> canvas.addElements(Arrays.<JQuickCanvasElement>asList(
                        JQuickBITestSupport.element("e2", 0, 0, 10, 10),
                        JQuickBITestSupport.element("e2", 20, 20, 10, 10))));
        assertEquals(version, canvas.getVersion());
        assertNull(canvas.getElement("e2"));
        JQuickBICanvasElement locked = JQuickBITestSupport.element("locked", 0, 0, 10, 10);
        locked.setLocked(true);
        canvas.addElement(locked);
        assertThrows(JQuickBIException.class, () -> canvas.moveElement("locked", 30, 30));
    }

    @Test
    void versionConflictAndMetadataAreAvailable() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.setMetadataValue("source", "designer");
        assertEquals("designer", canvas.getMetadata().get("source"));
        canvas.checkVersion(canvas.getVersion());
        assertThrows(JQuickBIException.class, () -> canvas.checkVersion(canvas.getVersion() + 1));
    }
}
