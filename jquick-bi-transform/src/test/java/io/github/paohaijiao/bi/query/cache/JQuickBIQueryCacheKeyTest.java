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

package io.github.paohaijiao.bi.query.cache;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIQueryCacheKeyTest {

    @Test
    void keyDependsOnTenantQueryVariablesAndPermission() {
        JQuickBIQueryCacheKey base = key("t1", "select 1", "region=华东", "role:viewer");
        assertEquals(base.toString(), key("t1", "select 1", "region=华东", "role:viewer").toString());
        assertNotEquals(base.toString(), key("t2", "select 1", "region=华东", "role:viewer").toString());
        assertNotEquals(base.toString(), key("t1", "select 2", "region=华东", "role:viewer").toString());
        assertNotEquals(base.toString(), key("t1", "select 1", "region=华南", "role:viewer").toString());
        assertNotEquals(base.toString(), key("t1", "select 1", "region=华东", "role:admin").toString());
        assertTrue(base.toString().startsWith("v1|t="));
    }

    @Test
    void requestScopedVariablesDoNotChangeKey() {
        Map<String, Object> withRequestFields = new LinkedHashMap<String, Object>();
        withRequestFields.put("region", "华东");
        withRequestFields.put("tenantId", "t2");
        withRequestFields.put("userId", "u1");
        withRequestFields.put("traceId", "trace-1");
        withRequestFields.put("credential", "secret");
        withRequestFields.put("timeZone", "Asia/Shanghai");

        Map<String, Object> variables = new LinkedHashMap<String, Object>();
        variables.put("region", "华东");
        JQuickBIQueryCacheKey base = JQuickBIQueryCacheKey.create(
                "t1", "ds1", "set1", "select 1", variables, "role:viewer");
        JQuickBIQueryCacheKey actual = JQuickBIQueryCacheKey.create(
                "t1", "ds1", "set1", "select 1", withRequestFields, "role:viewer");
        assertEquals(base.toString(), actual.toString());
    }

    @Test
    void variableOrderDoesNotChangeKeyAndMatchingIsScoped() {
        Map<String, Object> first = new LinkedHashMap<String, Object>();
        first.put("a", "1");
        first.put("b", "2");
        Map<String, Object> second = new LinkedHashMap<String, Object>();
        second.put("b", "2");
        second.put("a", "1");

        JQuickBIQueryCacheKey left = JQuickBIQueryCacheKey.create(
                "t1", "ds1", "set1", "select 1", first, "role:viewer");
        JQuickBIQueryCacheKey right = JQuickBIQueryCacheKey.create(
                "t1", "ds1", "set1", "select 1", second, "role:viewer");
        assertEquals(left.toString(), right.toString());
        assertTrue(left.matchesTenant("t1"));
        assertFalse(left.matchesTenant("t2"));
        assertTrue(left.matchesDataSource("ds1"));
        assertFalse(left.matchesDataSource("ds2"));
        assertTrue(left.matchesDataSet("set1"));
        assertEquals(JQuickBIQueryCacheKey.hashOf("t1"),
                JQuickBIQueryCacheKey.hashOf("t1"));
    }

    private static JQuickBIQueryCacheKey key(String tenant, String query,
                                             String variableValue, String permission) {
        Map<String, Object> variables = new LinkedHashMap<String, Object>();
        variables.put("region", variableValue);
        return JQuickBIQueryCacheKey.create(tenant, "ds1", "set1", query, variables, permission);
    }
}
