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

package io.github.paohaijiao.bi.designer.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** io/github/paohaijiao/bi/designer/client 包级业务测试。 */
class ClientPackageTest {

    /**
     * 校验脚本资源暴露回退内容与清单。
     */
    @Test
    void scriptResourceExposesFallbackAndManifest() {
        JQuickBIDesignerResource resource = JQuickBIDesignerResources.scriptResource();
        assertEquals(JQuickBIDesignerResources.SCRIPT_PATH, resource.getPath());
        assertEquals("form-post", resource.getFallback());
        assertEquals(1, JQuickBIDesignerResources.manifest().size());
    }
}
