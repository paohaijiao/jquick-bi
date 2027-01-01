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
package io.github.paohaijiao.bi.query;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionInjector;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionPlan;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIPermissionTest {

    private final JQuickBIPermissionInjector injector = new JQuickBIPermissionInjector();

    @Test
    void missingPermissionFailsClosed() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        JQuickBIContext context = JQuickBITestSupport.context("tenant-a");

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> injector.resolve(plan, context, null));

        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED, error.getErrorCode());
    }

    @Test
    void emptyRowFiltersFailClosed() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        JQuickDataPermission permission = new JQuickDataPermission();
        permission.setDataSetDefinitionId(JQuickBITestSupport.DATA_SET_ID);
        permission.setMaskedColumns(Arrays.asList("amount"));

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> injector.resolve(plan, JQuickBITestSupport.context("tenant-a"), permission));

        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED, error.getErrorCode());
    }

    @Test
    void malformedFilterAndMismatchedDataSetAreRejected() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        JQuickDataPermission malformed = new JQuickDataPermission();
        malformed.setDataSetDefinitionId(JQuickBITestSupport.DATA_SET_ID);
        malformed.setRowFilters(Collections.singletonList(
                new JQuickQueryFilter("bad-field", JQuickFilterOperator.EQ, "x")));
        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED,
                assertThrows(JQuickBIException.class,
                        () -> injector.resolve(plan, JQuickBITestSupport.context("tenant-a"), malformed))
                        .getErrorCode());

        JQuickDataPermission mismatched = JQuickBITestSupport.permission();
        mismatched.setDataSetDefinitionId("other");
        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED,
                assertThrows(JQuickBIException.class,
                        () -> injector.resolve(plan, JQuickBITestSupport.context("tenant-a"), mismatched))
                        .getErrorCode());
    }

    @Test
    void validPermissionProducesCanonicalPlan() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        JQuickBIPermissionPlan result = injector.resolve(
                plan, JQuickBITestSupport.context("tenant-a"), JQuickBITestSupport.permission());

        assertEquals(1, result.getRowFilters().size());
        assertTrue(result.getMaskedColumns().contains("amount"));
        assertTrue(result.getReferencedVariables().contains("tenantId"));
        assertTrue(result.getCanonical().contains("tenantId|EQ|{tenantId}"));
        assertTrue(result.getCanonical().contains("mask:amount"));
        assertEquals(new JQuickBIVariableRef("tenantId").getName(),
                ((JQuickBIVariableRef) result.getRowFilters().get(0).getValue()).getName());
    }
}
