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

package io.github.paohaijiao.bi.designer.placement;

import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.designer.support.JQuickBITestCanvas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** io/github/paohaijiao/bi/designer/placement 包级业务测试。 */
class PlacementPackageTest {

    /**
     * 校验放置校验器吸附坐标并校验版本。
     */
    @Test
    void placementValidatorSnapsCoordinatesAndChecksVersions() {
        assertEquals(10, JQuickBIPlacementValidator.snap(12, 17, JQuickLayoutType.GRID)[0]);
        JQuickBITestCanvas canvas = new JQuickBITestCanvas("c1");
        assertDoesNotThrow(() -> JQuickBIPlacementValidator.validateVersion(canvas, 0L));
    }
}
