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

package io.github.paohaijiao.bi.designer.coordinate;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/designer/coordinate 包级业务测试。 */
class CoordinatePackageTest {

    /**
     * 校验点与坐标转换的往返一致性。
     */
    @Test
    void pointAndCoordinateConversionRoundTrip() {
        JQuickBICanvasPoint point = new JQuickBICanvasPoint(12, 34);
        assertEquals(12, point.getX());
        assertEquals(34, point.getY());

        JQuickBICanvasPoint logical = JQuickBICanvasCoordinate.toCanvas(
                250, 210, 100, 50, 20, 10, 1.0);
        JQuickBICanvasPoint screen = JQuickBICanvasCoordinate.toScreen(
                logical.getX(), logical.getY(), 100, 50, 20, 10, 1.0);
        assertEquals(250, screen.getX());
        assertEquals(210, screen.getY());
        assertThrows(JQuickBIException.class,
                () -> JQuickBICanvasCoordinate.toCanvas(1, 1, 0, 0, 0, 0, -1));
    }
}
