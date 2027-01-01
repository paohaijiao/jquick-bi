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

package io.github.paohaijiao.bi.query.permission;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/query/permission 包级业务测试：行级权限注入与 fail-closed。 */
class PermissionPackageTest {

    private static JQuickBILogicalQuery query(String definitionId) {
        JQuickBILogicalQuery query = new JQuickBILogicalQuery();
        query.setDataSetDefinitionId(definitionId);
        return query;
    }

    /**
     * 校验权限注入器解析行级筛选与脱敏列清单。
     */
    @Test
    void injectorResolvesRowFiltersAndMaskedColumns() {
        JQuickDataPermission permission = new JQuickDataPermission();
        permission.setDataSetDefinitionId("ds-def-1");
        permission.setRowFilters(Arrays.asList(
                new JQuickQueryFilter("region", JQuickFilterOperator.EQ, "华东")));
        permission.setMaskedColumns(Collections.singletonList("phone"));

        JQuickBIPermissionPlan plan = new JQuickBIPermissionInjector()
                .resolve(query("ds-def-1"), null, permission);
        assertEquals(1, plan.getRowFilters().size());
        assertTrue(plan.getMaskedColumns().contains("phone"));
        assertNotNull(plan.getRowFilters());
    }

    /**
     * 校验权限注入器在缺少数据权限或行级条件时按 fail-closed 拒绝。
     */
    @Test
    void injectorFailsClosedWhenPermissionOrRowFilterMissing() {
        JQuickBIPermissionInjector injector = new JQuickBIPermissionInjector();
        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED,
                assertThrows(JQuickBIException.class,
                        () -> injector.resolve(query("ds-def-1"), null, null)).getErrorCode());

        JQuickDataPermission empty = new JQuickDataPermission();
        empty.setDataSetDefinitionId("ds-def-1");
        empty.setRowFilters(Collections.<JQuickQueryFilter>emptyList());
        empty.setFailClosed(true);
        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED,
                assertThrows(JQuickBIException.class,
                        () -> injector.resolve(query("ds-def-1"), null, empty)).getErrorCode());
    }
}
