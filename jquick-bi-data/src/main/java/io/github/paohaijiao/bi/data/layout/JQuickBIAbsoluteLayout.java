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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.layout.JQuickLayout;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.layout.JQuickRect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 绝对定位布局。元素坐标直接决定占位，允许通过坐标计算嵌套关系。
 */
@Priority(100)
public class JQuickBIAbsoluteLayout implements JQuickLayout {

    @Override
    public String getId() {
        return "data.absolute";
    }

    @Override
    public JQuickLayoutType getType() {
        return JQuickLayoutType.ABSOLUTE;
    }

    @Override
    public JQuickRect calculateBounds(JQuickCanvasElement element) {
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布元素不能为 null");
        }
        return new JQuickRect(element.getX(), element.getY(), element.getWidth(), element.getHeight());
    }

    @Override
    public boolean validatePlacement(JQuickCanvasElement element, JQuickCanvas canvas) {
        require(element, canvas);
        JQuickRect rect = JQuickBIRectResolver.absolute(canvas, element);
        if (!withinCanvas(canvas, rect)) {
            return false;
        }
        JQuickCanvasElement parent = element.getParentId() == null ? null : find(canvas, element.getParentId());
        if (element.getParentId() != null) {
            if (parent == null || !contains(JQuickBIRectResolver.absolute(canvas, parent), rect)) {
                return false;
            }
        }
        for (JQuickCanvasElement sibling : JQuickBIRectResolver.siblings(canvas, element)) {
            if (overlaps(rect, JQuickBIRectResolver.absolute(canvas, sibling))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<JQuickRect> calculateOccupancy(JQuickCanvas canvas) {
        if (canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布不能为 null");
        }
        List<JQuickCanvasElement> elements = new ArrayList<JQuickCanvasElement>(canvas.getElements());
        Collections.sort(elements, new Comparator<JQuickCanvasElement>() {
            @Override
            public int compare(JQuickCanvasElement first, JQuickCanvasElement second) {
                return first.getzIndex() - second.getzIndex();
            }
        });
        List<JQuickRect> rects = new ArrayList<JQuickRect>();
        for (JQuickCanvasElement element : elements) {
            rects.add(JQuickBIRectResolver.absolute(canvas, element));
        }
        return rects;
    }

    protected boolean withinCanvas(JQuickCanvas canvas, JQuickRect rect) {
        return rect.getX() >= 0 && rect.getY() >= 0
                && rect.getX() + rect.getWidth() <= canvas.getWidth()
                && rect.getY() + rect.getHeight() <= canvas.getHeight();
    }

    protected boolean contains(JQuickRect outer, JQuickRect inner) {
        return inner.getX() >= outer.getX()
                && inner.getY() >= outer.getY()
                && inner.getX() + inner.getWidth() <= outer.getX() + outer.getWidth()
                && inner.getY() + inner.getHeight() <= outer.getY() + outer.getHeight();
    }

    private void require(JQuickCanvasElement element, JQuickCanvas canvas) {
        if (element == null || canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布与元素均不能为 null");
        }
        if (element.getWidth() <= 0 || element.getHeight() <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "元素尺寸必须大于 0");
        }
    }

    private JQuickCanvasElement find(JQuickCanvas canvas, String id) {
        for (JQuickCanvasElement element : canvas.getElements()) {
            if (id.equals(element.getId())) {
                return element;
            }
        }
        return null;
    }
}
