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

package io.github.paohaijiao.bi.data.layout;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.layout.JQuickRect;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LayoutPackageTest {

    /**
     * 校验栅格布局的坐标吸附与尺寸向上取整。
     */
    @Test
    void gridLayoutSnapsCoordinatesAndCeilsSize() {
        JQuickBIGridLayout layout = new JQuickBIGridLayout(10, 12);
        assertEquals("data.grid", layout.getId());
        assertEquals(JQuickLayoutType.GRID, layout.getType());
        assertEquals(10, layout.snapToGrid(13));
        assertEquals(20, layout.snapToGrid(16));
        JQuickRect bounds = layout.calculateBounds(JQuickBITestSupport.element("e1", 13, 22, 21, 9));
        assertEquals(10, bounds.getX());
        assertEquals(20, bounds.getY());
        assertEquals(30, bounds.getWidth());
        assertEquals(10, bounds.getHeight());
    }

    /**
     * 校验栅格布局拒绝非法步长与 null 元素。
     */
    @Test
    void gridLayoutRejectsInvalidConfigAndNullElement() {
        assertEquals(JQuickErrorCode.PARAM_INVALID, assertThrows(JQuickBIException.class, () -> new JQuickBIGridLayout(0, 12)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> new JQuickBIGridLayout().calculateBounds(null)).getErrorCode());
    }
}
