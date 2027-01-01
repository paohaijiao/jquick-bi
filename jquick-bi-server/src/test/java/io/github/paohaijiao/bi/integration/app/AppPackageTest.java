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

package io.github.paohaijiao.bi.integration.app;

import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** io/github/paohaijiao/bi/integration/app 包级业务测试。 */
class AppPackageTest {

    /**
     * 校验测试夹具构造一致的画布与语义定义。
     */
    @Test
    void fixturesBuildConsistentCanvasAndSemanticDefinition() {
        JQuickBICanvas canvas = JQuickBIIntegrationFixtures.canvas();
        assertEquals(JQuickBIIntegrationFixtures.CANVAS_ID, canvas.getId());
        assertFalse(canvas.getElements().isEmpty());
        assertEquals(JQuickBIIntegrationFixtures.DATA_SET_DEFINITION_ID,
                JQuickBIIntegrationFixtures.definition().getId());
        assertEquals(JQuickBIIntegrationFixtures.DATA_SOURCE_ID,
                JQuickBIIntegrationFixtures.dataSource(
                        java.util.Collections.<String, Object>emptyMap()).getId());
    }
}
