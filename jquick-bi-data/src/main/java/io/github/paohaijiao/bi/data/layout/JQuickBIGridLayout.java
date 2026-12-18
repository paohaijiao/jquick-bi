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
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 栅格布局。坐标吸附到网格步长，尺寸向上取整到网格步长。
 */
@Priority(200)
@Data
public class JQuickBIGridLayout implements JQuickLayout {

    private int gridStep = 10;

    private int columns = 12;

    public JQuickBIGridLayout() {
    }

    public JQuickBIGridLayout(int gridStep, int columns) {
        if (gridStep <= 0 || columns <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "网格步长与列数必须大于 0");
        }
        this.gridStep = gridStep;
        this.columns = columns;
    }

    @Override
    public String getId() {
        return "data.grid";
    }

    @Override
    public JQuickLayoutType getType() {
        return JQuickLayoutType.GRID;
    }

    @Override
    public int snapToGrid(int value) {
        return (int) Math.round((double) value / gridStep) * gridStep;
    }

    @Override
    public JQuickRect calculateBounds(JQuickCanvasElement element) {
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布元素不能为 null");
        }
        int x = snapToGrid(element.getX());
        int y = snapToGrid(element.getY());
        int width = ceilToGrid(element.getWidth());
        int height = ceilToGrid(element.getHeight());
        return new JQuickRect(x, y, width, height);
    }

    @Override
    public boolean validatePlacement(JQuickCanvasElement element, JQuickCanvas canvas) {
        if (element == null || canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布与元素均不能为 null");
        }
        JQuickRect rect = calculateBounds(element);
        if (rect.getX() < 0 || rect.getY() < 0
                || rect.getX() + rect.getWidth() > canvas.getWidth()
                || rect.getY() + rect.getHeight() > canvas.getHeight()) {
            return false;
        }
        for (JQuickCanvasElement sibling : JQuickBIRectResolver.siblings(canvas, element)) {
            if (overlaps(rect, calculateBounds(sibling))) {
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
                JQuickRect firstRect = calculateBounds(first);
                JQuickRect secondRect = calculateBounds(second);
                int byY = firstRect.getY() - secondRect.getY();
                return byY != 0 ? byY : firstRect.getX() - secondRect.getX();
            }
        });
        List<JQuickRect> rects = new ArrayList<JQuickRect>();
        for (JQuickCanvasElement element : elements) {
            rects.add(calculateBounds(element));
        }
        return rects;
    }

    private int ceilToGrid(int value) {
        int result = (int) Math.ceil((double) value / gridStep) * gridStep;
        return result <= 0 ? gridStep : result;
    }
}
