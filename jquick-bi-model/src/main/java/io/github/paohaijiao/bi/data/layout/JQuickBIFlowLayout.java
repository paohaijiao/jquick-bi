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
 * 流式布局。根元素按层级顺序横向排列，超出画布宽度后换行。
 */
@Priority(300)
public class JQuickBIFlowLayout implements JQuickLayout {

    @Override
    public String getId() {
        return "data.flow";
    }

    @Override
    public JQuickLayoutType getType() {
        return JQuickLayoutType.FLOW;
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
        if (element == null || canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布与元素均不能为 null");
        }
        if (element.getWidth() <= 0 || element.getHeight() <= 0) {
            return false;
        }
        if (element.getParentId() != null) {
            JQuickCanvasElement parent = find(canvas, element.getParentId());
            if (parent == null) {
                return false;
            }
        }
        return element.getWidth() <= canvas.getWidth();
    }

    @Override
    public List<JQuickRect> calculateOccupancy(JQuickCanvas canvas) {
        if (canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布不能为 null");
        }
        List<JQuickCanvasElement> roots = JQuickBIRectResolver.roots(canvas);
        Collections.sort(roots, new Comparator<JQuickCanvasElement>() {
            @Override
            public int compare(JQuickCanvasElement first, JQuickCanvasElement second) {
                return first.getzIndex() - second.getzIndex();
            }
        });
        List<JQuickRect> rects = new ArrayList<JQuickRect>();
        int x = 0;
        int y = 0;
        int rowHeight = 0;
        for (JQuickCanvasElement element : roots) {
            int width = element.getWidth();
            int height = element.getHeight();
            if (x > 0 && x + width > canvas.getWidth()) {
                x = 0;
                y += rowHeight;
                rowHeight = 0;
            }
            rects.add(new JQuickRect(x, y, width, height));
            x += width;
            rowHeight = Math.max(rowHeight, height);
        }
        return rects;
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
