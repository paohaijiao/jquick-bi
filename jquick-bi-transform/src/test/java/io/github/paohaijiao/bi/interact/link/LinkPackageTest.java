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

package io.github.paohaijiao.bi.interact.link;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/interact/link 包级业务测试。 */
class LinkPackageTest {

    /**
     * 校验链接解析器查找传递目标并拒绝循环。
     */
    @Test
    void linkResolverFindsTransitiveTargetsAndRejectsCycles() {
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("sourceId", "chart-1");
        Map<String, Object> links = new LinkedHashMap<String, Object>();
        links.put("chart-1", Arrays.asList("table-1"));
        links.put("table-1", Arrays.asList("filter-1"));
        params.put("links", links);

        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setParams(params);
        JQuickBILinkResolution resolution = JQuickBILinkResolver.resolve(interaction);
        assertEquals("chart-1", resolution.getSource());
        assertEquals(Arrays.asList("table-1", "filter-1"), resolution.getTargets());

        links.put("filter-1", Arrays.asList("chart-1"));
        assertThrows(JQuickBIException.class, () -> JQuickBILinkResolver.resolve(interaction));
    }
}
