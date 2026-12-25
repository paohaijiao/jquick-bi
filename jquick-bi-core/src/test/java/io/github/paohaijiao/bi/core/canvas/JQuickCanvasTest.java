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
package io.github.paohaijiao.bi.core.canvas;

import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * canvas 包单元测试：元素类型/发布状态枚举契约，以及画布元素增删改与版本号行为。
 */
class JQuickCanvasTest {

    private static boolean contains(JQuickElementType[] values, JQuickElementType target) {
        for (JQuickElementType v : values) {
            if (v == target) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLockedDefault() {
        return false;
    }

    @Test
    void elementTypeEnumCoversAllKinds() {
        JQuickElementType[] values = JQuickElementType.values();
        assertEquals(8, values.length);
        assertTrue(contains(values, JQuickElementType.CHART));
        assertTrue(contains(values, JQuickElementType.TABLE));
        assertTrue(contains(values, JQuickElementType.CONTAINER));
        assertTrue(contains(values, JQuickElementType.CUSTOM));
        assertEquals(JQuickElementType.TEXT, JQuickElementType.valueOf("TEXT"));
    }

    @Test
    void publishStatusEnumCoversLifecycle() {
        assertEquals(3, JQuickPublishStatus.values().length);
        assertEquals(JQuickPublishStatus.DRAFT, JQuickPublishStatus.valueOf("DRAFT"));
        assertEquals(JQuickPublishStatus.PUBLISHED, JQuickPublishStatus.valueOf("PUBLISHED"));
        assertEquals(JQuickPublishStatus.ARCHIVED, JQuickPublishStatus.valueOf("ARCHIVED"));
    }

    @Test
    void canvasAddGetRemoveUpdateAndVersion() {
        StubCanvas canvas = new StubCanvas("c1", 800, 600);
        StubElement element = new StubElement("e1", JQuickElementType.TEXT);

        assertEquals("c1", canvas.getId());
        assertEquals(800, canvas.getWidth());
        assertEquals(600, canvas.getHeight());
        assertEquals(JQuickPublishStatus.DRAFT, canvas.getPublishStatus());
        assertEquals(0, canvas.getVersion());
        assertNull(canvas.getElement("missing"));

        canvas.addElement(element);
        assertEquals(1, canvas.getElements().size());
        assertEquals(element, canvas.getElement("e1"));

        canvas.incrementVersion();
        assertEquals(1, canvas.getVersion());

        StubElement moved = new StubElement("e1", JQuickElementType.TEXT);
        moved.x = 42;
        canvas.updateElement(moved);
        assertEquals(42, canvas.getElement("e1").getX());

        canvas.removeElement("e1");
        assertTrue(canvas.getElements().isEmpty());
    }

    @Test
    void canvasElementCoordinatesAndVisibility() {
        StubElement e = new StubElement("e2", JQuickElementType.CHART);
        e.setX(10);
        e.setY(20);
        e.setWidth(100);
        e.setHeight(50);
        e.setzIndex(7);

        assertEquals(JQuickElementType.CHART, e.getElementType());
        assertEquals(10, e.getX());
        assertEquals(20, e.getY());
        assertEquals(100, e.getWidth());
        assertEquals(50, e.getHeight());
        assertEquals(7, e.getzIndex());
        assertTrue(e.isVisible());
        assertFalse(e.isLocked());
        assertNull(e.getParentId());
        assertNotNull(e.getProperties());
        assertNull(e.getBinding());
    }

    private static final class StubCanvas implements JQuickCanvas {

        private final String id;

        private final int width;

        private final int height;

        private final Map<String, JQuickCanvasElement> elements = new LinkedHashMap<String, JQuickCanvasElement>();

        private long version;

        private JQuickPublishStatus publishStatus = JQuickPublishStatus.DRAFT;

        StubCanvas(String id, int width, int height) {
            this.id = id;
            this.width = width;
            this.height = height;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return id;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public String getBackground() {
            return "#FFFFFF";
        }

        public String getThemeRef() {
            return null;
        }

        public long getVersion() {
            return version;
        }

        public JQuickPublishStatus getPublishStatus() {
            return publishStatus;
        }

        public long getPublishedAt() {
            return 0L;
        }

        public Map<String, Object> getMetadata() {
            return Collections.emptyMap();
        }

        public Collection<JQuickCanvasElement> getElements() {
            return Collections.unmodifiableCollection(elements.values());
        }

        public JQuickCanvasElement getElement(String id) {
            return elements.get(id);
        }

        public void addElement(JQuickCanvasElement element) {
            elements.put(element.getId(), element);
        }

        public void removeElement(String id) {
            elements.remove(id);
        }

        public void updateElement(JQuickCanvasElement element) {
            elements.put(element.getId(), element);
        }

        public void incrementVersion() {
            version++;
        }
    }

    private static final class StubElement implements JQuickCanvasElement {
        private final String id;

        private final JQuickElementType type;


        private int x;

        private int y;

        private int width = 100;

        private int height = 100;

        private int zIndex;

        private boolean visible = true;

        StubElement(String id, JQuickElementType type) {
            this.id = id;
            this.type = type;
        }

        public String getId() {
            return id;
        }

        public JQuickElementType getElementType() {
            return type;
        }

        public int getX() {
            return x;
        }

        public void setX(int x) {
            this.x = x;
        }

        public int getY() {
            return y;
        }

        public void setY(int y) {
            this.y = y;
        }

        public int getWidth() {
            return width;
        }

        public void setWidth(int width) {
            this.width = width;
        }

        public int getHeight() {
            return height;
        }

        public void setHeight(int height) {
            this.height = height;
        }

        public int getzIndex() {
            return zIndex;
        }

        public void setzIndex(int zIndex) {
            this.zIndex = zIndex;
        }

        public boolean isVisible() {
            return visible;
        }

        public boolean isLocked() {
            return isLockedDefault();
        }

        public String getParentId() {
            return null;
        }

        public JQuickBinding getBinding() {
            return null;
        }

        public io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration getStyle() {
            return null;
        }

        public Map<String, Object> getProperties() {
            return Collections.emptyMap();
        }
    }
}
