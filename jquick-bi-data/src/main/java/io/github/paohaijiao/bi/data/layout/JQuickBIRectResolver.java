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
package io.github.paohaijiao.bi.data.layout;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.layout.JQuickRect;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 布局矩形解析工具。对数据模块画布使用绝对坐标解析，对其他实现退回元素自身坐标。
 */
public final class JQuickBIRectResolver {

    private JQuickBIRectResolver() {
    }

    public static JQuickRect absolute(JQuickCanvas canvas, JQuickCanvasElement element) {
        if (canvas instanceof JQuickBICanvas) {
            JQuickBICanvas biCanvas = (JQuickBICanvas) canvas;
            if (biCanvas.getElement(element.getId()) != null) {
                return biCanvas.absoluteRect(element.getId());
            }
            int x = element.getX();
            int y = element.getY();
            Set<String> visited = new HashSet<String>();
            visited.add(element.getId());
            String parentId = element.getParentId();
            while (parentId != null && visited.add(parentId)) {
                JQuickCanvasElement parent = biCanvas.getElement(parentId);
                if (parent == null) {
                    break;
                }
                x += parent.getX();
                y += parent.getY();
                parentId = parent.getParentId();
            }
            return new JQuickRect(x, y, element.getWidth(), element.getHeight());
        }
        return new JQuickRect(element.getX(), element.getY(), element.getWidth(), element.getHeight());
    }

    public static List<JQuickCanvasElement> roots(JQuickCanvas canvas) {
        List<JQuickCanvasElement> roots = new ArrayList<JQuickCanvasElement>();
        for (JQuickCanvasElement element : canvas.getElements()) {
            if (element.getParentId() == null) {
                roots.add(element);
            }
        }
        return roots;
    }

    public static List<JQuickCanvasElement> siblings(JQuickCanvas canvas, JQuickCanvasElement element) {
        List<JQuickCanvasElement> siblings = new ArrayList<JQuickCanvasElement>();
        String parentId = element.getParentId();
        for (JQuickCanvasElement candidate : canvas.getElements()) {
            if (candidate.getId().equals(element.getId())) {
                continue;
            }
            if (parentId == null ? candidate.getParentId() == null : parentId.equals(candidate.getParentId())) {
                siblings.add(candidate);
            }
        }
        return siblings;
    }
}
