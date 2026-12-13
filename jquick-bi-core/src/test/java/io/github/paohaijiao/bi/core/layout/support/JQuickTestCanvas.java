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
package io.github.paohaijiao.bi.core.layout.support;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 画布测试实现，用于验证布局策略与渲染编排。
 */
public class JQuickTestCanvas implements JQuickCanvas {

    private String id;
    private String name;
    private int width;
    private int height;
    private String background;
    private String themeRef;
    private long version;
    private JQuickPublishStatus publishStatus = JQuickPublishStatus.DRAFT;
    private long publishedAt;
    private Map<String, Object> metadata = new LinkedHashMap<String, Object>();
    private Map<String, JQuickCanvasElement> elements = new LinkedHashMap<String, JQuickCanvasElement>();

    /**
     * 构造测试画布。
     *
     * @param id     画布标识
     * @param width  画布宽度
     * @param height 画布高度
     */
    public JQuickTestCanvas(String id, int width, int height) {
        this.id = id;
        this.name = id;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public String getBackground() {
        return background;
    }

    /**
     * 设置背景描述。
     *
     * @param background 背景描述
     */
    public void setBackground(String background) {
        this.background = background;
    }

    @Override
    public String getThemeRef() {
        return themeRef;
    }

    /**
     * 设置主题引用。
     *
     * @param themeRef 主题引用
     */
    public void setThemeRef(String themeRef) {
        this.themeRef = themeRef;
    }

    @Override
    public long getVersion() {
        return version;
    }

    @Override
    public JQuickPublishStatus getPublishStatus() {
        return publishStatus;
    }

    /**
     * 设置发布状态。
     *
     * @param publishStatus 发布状态
     */
    public void setPublishStatus(JQuickPublishStatus publishStatus) {
        this.publishStatus = publishStatus;
    }

    @Override
    public long getPublishedAt() {
        return publishedAt;
    }

    /**
     * 设置发布时间。
     *
     * @param publishedAt 发布时间
     */
    public void setPublishedAt(long publishedAt) {
        this.publishedAt = publishedAt;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return Collections.unmodifiableMap(metadata);
    }

    @Override
    public Collection<JQuickCanvasElement> getElements() {
        return Collections.unmodifiableCollection(elements.values());
    }

    @Override
    public JQuickCanvasElement getElement(String id) {
        return elements.get(id);
    }

    @Override
    public void addElement(JQuickCanvasElement element) {
        if (elements.containsKey(element.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_ELEMENT_DUPLICATE, element.getId());
        }
        elements.put(element.getId(), element);
    }

    @Override
    public void removeElement(String id) {
        elements.remove(id);
    }

    @Override
    public void updateElement(JQuickCanvasElement element) {
        if (!elements.containsKey(element.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, element.getId());
        }
        elements.put(element.getId(), element);
    }

    @Override
    public void incrementVersion() {
        version++;
    }
}
