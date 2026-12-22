/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.core.query;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryCache;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryExecutor;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 查询执行、缓存与数据权限测试。
 */
class JQuickQueryContractTest {

    private final JQuickBIContext context = JQuickBIContext.builder().tenantId("tenant-a").build();

    @Test
    void executorReturnsCoreDataSetForSupportedDataSource() {
        JQuickDataSourceConfig config = new JQuickDataSourceConfig();
        config.setId("ds-1");
        config.setType(JQuickDataSourceType.DATABASE);
        JQuickQueryExecutor executor = new StubExecutor();

        assertTrue(executor.supports(config));
        JQuickBIDataSet result = executor.execute(request(), context);
        assertEquals("result", result.getName());
        assertEquals(1, result.firstTable().rowCount());
    }

    @Test
    void executorRejectsMissingRequest() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new StubExecutor().execute(null, context)).getErrorCode());
    }

    @Test
    void cacheStoresAndInvalidatesByTenant() {
        JQuickQueryCache cache = new StubCache();
        cache.put("tenant-a|query-1", dataset(), 60000L);
        cache.put("tenant-b|query-1", dataset(), 60000L);

        assertNotNull(cache.get("tenant-a|query-1"));
        cache.invalidateByTenant("tenant-a");
        assertNull(cache.get("tenant-a|query-1"));
        assertNotNull(cache.get("tenant-b|query-1"));
        cache.clear();
        assertNull(cache.get("tenant-b|query-1"));
    }

    @Test
    void dataPermissionDefaultsToFailClosedAndExposesImmutableFilters() {
        JQuickDataPermission permission = new JQuickDataPermission();
        permission.setDataSetDefinitionId("dataset-1");
        assertTrue(permission.isEmpty());
        assertTrue(permission.isFailClosed());

        permission.setRowFilters(Collections.singletonList(
                new JQuickQueryFilter("tenant_id", JQuickFilterOperator.EQ, "tenant-a")));
        assertFalse(permission.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> permission.getRowFilters().clear());
    }

    @Test
    void queryRequestBuilderAppliesFieldsAndValidatesPagination() {
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .id("query-1")
                .dataSetDefinitionId("dataset-1")
                .dimension("region")
                .metric("amount")
                .filter(new JQuickQueryFilter("status", JQuickFilterOperator.EQ, "PAID"))
                .sort(new JQuickQuerySort("amount", false))
                .page(2, 50)
                .timeoutMillis(12000L)
                .build();

        assertEquals("dataset-1", request.getDataSetDefinitionId());
        assertEquals(2, request.getPageNo());
        assertEquals(50, request.getPageSize());
        assertEquals(12000L, request.getTimeoutMillis());
        assertEquals(JQuickFilterOperator.EQ, request.getFilters().get(0).getOperator());
        assertFalse(request.getSorts().get(0).isAscending());
        assertThrows(JQuickBIException.class, () -> request.setPageNo(0));
    }

    @Test
    void dataPermissionSurvivesJsonRoundTrip() {
        JQuickDataPermission source = new JQuickDataPermission();
        source.setDataSetDefinitionId("dataset-1");
        source.setPrincipalId("user-1");
        source.setRowFilters(Arrays.asList(
                new JQuickQueryFilter("tenant_id", JQuickFilterOperator.EQ, "tenant-a"),
                new JQuickQueryFilter("amount", JQuickFilterOperator.GE, 100)));
        source.setMaskedColumns(Collections.singletonList("phone"));

        JQuickDataPermission restored = JQuickJsonUtils.fromJson(
                JQuickJsonUtils.toJson(source), JQuickDataPermission.class);
        assertEquals("dataset-1", restored.getDataSetDefinitionId());
        assertEquals(2, restored.getRowFilters().size());
        assertEquals(JQuickFilterOperator.GE, restored.getRowFilters().get(1).getOperator());
        assertEquals("phone", restored.getMaskedColumns().get(0));
        assertTrue(restored.isFailClosed());
    }

    private static JQuickQueryRequest request() {
        return JQuickQueryRequest.builder().dataSetDefinitionId("dataset-1").build();
    }

    private static JQuickBIDataSet dataset() {
        JQuickBIColumn column = new JQuickBIColumn("value", "值", JQuickDataType.STRING, false, 0);
        JQuickBIRow row = new JQuickBIRow(Collections.singletonList("value"), Collections.<Object>singletonList("data"));
        return new JQuickBIDataSet("result", new JQuickBIDataTable("result", Collections.singletonList(column),
                Collections.singletonList(row)));
    }

    private static class StubExecutor implements JQuickQueryExecutor {

        @Override
        public String getId() {
            return "stub";
        }

        @Override
        public boolean supports(JQuickDataSourceConfig config) {
            return config.getType() == JQuickDataSourceType.DATABASE;
        }

        @Override
        public JQuickBIDataSet execute(JQuickQueryRequest request, JQuickBIContext context) {
            if (request == null || context == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询请求与上下文均不能为空");
            }
            return dataset();
        }
    }

    private static class StubCache implements JQuickQueryCache {

        private final Map<String, JQuickBIDataSet> entries = new HashMap<String, JQuickBIDataSet>();

        @Override
        public String getId() {
            return "stub";
        }

        @Override
        public JQuickBIDataSet get(String key) {
            return entries.get(key);
        }

        @Override
        public void put(String key, JQuickBIDataSet dataSet, long ttlMillis) {
            entries.put(key, dataSet);
        }

        @Override
        public void invalidate(String key) {
            entries.remove(key);
        }

        @Override
        public void invalidateByDataSource(String dataSourceId) {
            removeKeysStartingWith(dataSourceId + "|");
        }

        @Override
        public void invalidateByTenant(String tenantId) {
            removeKeysStartingWith(tenantId + "|");
        }

        @Override
        public void clear() {
            entries.clear();
        }

        private void removeKeysStartingWith(String prefix) {
            Iterator<String> iterator = entries.keySet().iterator();
            while (iterator.hasNext()) {
                if (iterator.next().startsWith(prefix)) {
                    iterator.remove();
                }
            }
        }
    }
}
