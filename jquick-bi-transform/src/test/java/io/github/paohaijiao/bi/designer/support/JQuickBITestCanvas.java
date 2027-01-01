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
package io.github.paohaijiao.bi.designer.support;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用画布。仅维护元素与版本，不包含布局算法。
 */
public final class JQuickBITestCanvas implements JQuickCanvas {

    private final String id;

    private final Map<String, JQuickCanvasElement> elements =
            new LinkedHashMap<String, JQuickCanvasElement>();

    private long version;

    /**
     * 创建画布。
     *
     * @param id 画布标识
     */
    public JQuickBITestCanvas(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return id;
    }

    @Override
    public int getWidth() {
        return 2000;
    }

    @Override
    public int getHeight() {
        return 1200;
    }

    @Override
    public String getBackground() {
        return "#ffffff";
    }

    @Override
    public String getThemeRef() {
        return null;
    }

    @Override
    public long getVersion() {
        return version;
    }

    @Override
    public JQuickPublishStatus getPublishStatus() {
        return JQuickPublishStatus.DRAFT;
    }

    @Override
    public long getPublishedAt() {
        return 0L;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return Collections.emptyMap();
    }

    @Override
    public Collection<JQuickCanvasElement> getElements() {
        return Collections.unmodifiableCollection(new ArrayList<JQuickCanvasElement>(elements.values()));
    }

    @Override
    public JQuickCanvasElement getElement(String elementId) {
        return elements.get(elementId);
    }

    @Override
    public void addElement(JQuickCanvasElement element) {
        elements.put(element.getId(), element);
        incrementVersion();
    }

    @Override
    public void removeElement(String elementId) {
        elements.remove(elementId);
        incrementVersion();
    }

    @Override
    public void updateElement(JQuickCanvasElement element) {
        elements.put(element.getId(), element);
        incrementVersion();
    }

    @Override
    public void incrementVersion() {
        version++;
    }
}
