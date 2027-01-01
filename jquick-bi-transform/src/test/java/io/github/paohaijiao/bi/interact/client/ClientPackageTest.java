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

package io.github.paohaijiao.bi.interact.client;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/interact/client 包级业务测试。 */
class ClientPackageTest {

    /**
     * 校验脚本资源暴露回退内容与清单。
     */
    @Test
    void scriptResourceExposesFallbackAndManifest() {
        JQuickBIClientResource resource = JQuickBIClientResources.scriptResource();
        assertEquals(JQuickBIClientResources.SCRIPT_PATH, resource.getPath());
        assertTrue(resource.getContentType().contains("javascript"));
        assertEquals("form-get", resource.getFallback());
        assertTrue(resource.getContent().contains("buildFallbackUrl"));
        assertEquals(resource.getContent(), JQuickBIClientResources.script());

        List<JQuickBIClientResource> manifest = JQuickBIClientResources.manifest();
        assertEquals(1, manifest.size());
        assertFalse(manifest.isEmpty());
    }
}
