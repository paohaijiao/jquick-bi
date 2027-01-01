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
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.query.convert.JQuickBIConnectorQueryBuilder;
import io.github.paohaijiao.bi.query.exec.JQuickBIVariableBinder;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionInjector;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionPlan;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalField;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIConnectorQueryBuilderTest {

    @Test
    void buildsConnectorQueryWithMappingsTypesAndPermission() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        plan.addField(new JQuickBILogicalField("customer", "客户", "profile", "$.profile.name",
                JQuickDataType.STRING, null, null));
        JQuickBIContext context = JQuickBITestSupport.context("tenant-a");
        JQuickBIPermissionPlan permission =
                new JQuickBIPermissionInjector().resolve(plan, context, JQuickBITestSupport.permission());

        String sql = JQuickBIConnectorQueryBuilder.build(plan, permission);

        assertTrue(sql.startsWith("SELECT "));
        assertTrue(sql.contains("field(region) -> region:string"));
        assertTrue(sql.contains("field(amount) -> amount:double"));
        assertTrue(sql.contains("path('$.profile.name') -> customer:string"));
        assertTrue(sql.contains("FROM MYSQL("));
        assertTrue(sql.contains("credential: {credential}"));
        assertTrue(sql.contains("permissionRow0: 'tenantId EQ {tenantId}'"));
        assertTrue(sql.contains("pageSize: 1000"));
    }

    @Test
    void undeclaredVariableIsRejected() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        plan.addConnectorProperty("owner", new JQuickBIVariableRef("owner"));
        JQuickBIContext context = JQuickBITestSupport.context("tenant-a");
        JQuickBIPermissionPlan permission =
                new JQuickBIPermissionInjector().resolve(plan, context, JQuickBITestSupport.permission());
        String sql = JQuickBIConnectorQueryBuilder.build(plan, permission);
        Map<String, Object> variables = JQuickBIVariableBinder.bind(plan, context, permission);

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> JQuickBIVariableBinder.validate(sql, variables));

        assertTrue(error.getMessage().contains("owner"));
    }

    @Test
    void declaredContextVariableIsBound() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        plan.allowVariable("locale");
        plan.addConnectorProperty("lang", new JQuickBIVariableRef("locale"));
        JQuickBIContext context = JQuickBITestSupport.context("tenant-a");
        JQuickBIPermissionPlan permission =
                new JQuickBIPermissionInjector().resolve(plan, context, JQuickBITestSupport.permission());
        String sql = JQuickBIConnectorQueryBuilder.build(plan, permission);
        Map<String, Object> variables = JQuickBIVariableBinder.bind(plan, context, permission);

        JQuickBIVariableBinder.validate(sql, variables);
        assertEquals("zh_CN", variables.get("locale"));
        assertEquals("tenant-a", variables.get("tenantId"));
        assertEquals("credential-ref", variables.get("credential"));
    }
}
