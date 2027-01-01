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

package io.github.paohaijiao.bi.designer.material;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/designer/material 包级业务测试。 */
class MaterialPackageTest {

    /**
     * 校验素材面板仅包含免费元素。
     */
    @Test
    void materialPanelContainsFreeElementsOnly() {
        List<String> ids = new ArrayList<String>();
        for (JQuickBIMaterial material : JQuickBIDesignerMaterials.allowed(
                JQuickBIContext.builder().build())) {
            ids.add(material.getId());
        }
        assertTrue(ids.contains("element.text"));
        assertFalse(ids.contains("element.paid"));
        assertTrue(JQuickBIDesignerMaterials.defaults("text") != null);
    }
}
