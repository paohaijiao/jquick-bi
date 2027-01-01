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
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryCache;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryExecutor;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDefaultConnectorAdapter;
import io.github.paohaijiao.bi.query.cache.JQuickBIInMemoryQueryCache;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryExecutor;
import io.github.paohaijiao.bi.query.plan.JQuickBIQueryPlanRegistry;
import io.github.paohaijiao.bi.query.proxy.JQuickBIQueryServiceProxy;
import io.github.paohaijiao.bi.query.registry.JQuickBIDataSourceRegistry;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIProxyAndSpiTest {

    @Test
    void proxyExposesReadOnlyQueryService() {
        JQuickBIQueryExecutor executor = new JQuickBIQueryExecutor(
                new JQuickBIDataSourceRegistry(
                        Collections.singletonList(new JQuickBIDefaultConnectorAdapter())),
                new JQuickBIQueryPlanRegistry(), null, null, 1000L) {
            @Override
            public JQuickBIDataSet execute(JQuickQueryRequest request, JQuickBIContext context) {
                return JQuickBITestSupport.biDataSet("proxy");
            }
        };
        JQuickBIContext context = JQuickBITestSupport.context("tenant-a");
        OrderService service = JQuickBIQueryServiceProxy.create(OrderService.class, executor, context);

        assertEquals("proxy", service.query(JQuickBITestSupport.request()).getName());

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> JQuickBIQueryServiceProxy.create(OrderService.class, executor, context)
                        .invalid(JQuickBITestSupport.request()));
        assertEquals(JQuickErrorCode.PARAM_INVALID, error.getErrorCode());
    }

    @Test
    void implementationsAreRegisteredThroughSpi() {
        List<JQuickQueryExecutor> executors = JQuickSpiRegistry.byPriority(JQuickQueryExecutor.class);
        List<JQuickQueryCache> caches = JQuickSpiRegistry.byPriority(JQuickQueryCache.class);
        List<JQuickBIConnectorAdapter> adapters =
                JQuickSpiRegistry.byPriority(JQuickBIConnectorAdapter.class);

        assertTrue(executors.stream().anyMatch(item -> item instanceof JQuickBIQueryExecutor));
        assertTrue(caches.stream().anyMatch(item -> item instanceof JQuickBIInMemoryQueryCache));
        assertTrue(adapters.stream().anyMatch(item -> item instanceof JQuickBIDefaultConnectorAdapter));
    }

    interface OrderService {
        JQuickBIDataSet query(JQuickQueryRequest request);

        String invalid(JQuickQueryRequest request);
    }
}
