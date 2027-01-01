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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.layout.JQuickLayout;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.layout.JQuickRect;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试用布局策略。只检查非负坐标与画布边界，并吸附到 10 像素网格。
 */
@Priority(100)
public final class JQuickBITestLayout implements JQuickLayout {

    @Override
    public String getId() {
        return "jquick-designer-test-layout";
    }

    @Override
    public JQuickLayoutType getType() {
        return JQuickLayoutType.GRID;
    }

    @Override
    public JQuickRect calculateBounds(JQuickCanvasElement element) {
        return new JQuickRect(element.getX(), element.getY(),
                Math.max(1, element.getWidth()), Math.max(1, element.getHeight()));
    }

    @Override
    public boolean validatePlacement(JQuickCanvasElement element, JQuickCanvas canvas) {
        if (element == null || canvas == null) {
            return false;
        }
        return element.getX() >= 0 && element.getY() >= 0
                && element.getX() + element.getWidth() <= canvas.getWidth()
                && element.getY() + element.getHeight() <= canvas.getHeight();
    }

    @Override
    public List<JQuickRect> calculateOccupancy(JQuickCanvas canvas) {
        List<JQuickRect> result = new ArrayList<JQuickRect>();
        for (JQuickCanvasElement element : canvas.getElements()) {
            result.add(calculateBounds(element));
        }
        return result;
    }

    @Override
    public int snapToGrid(int value) {
        return ((value + 5) / 10) * 10;
    }
}
