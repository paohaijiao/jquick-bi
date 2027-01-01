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
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;
import io.github.paohaijiao.bi.query.adapter.JQuickBIConnectorRequest;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDataSourceMetadata;
import io.github.paohaijiao.bi.query.cache.JQuickBIInMemoryQueryCache;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryExecutor;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryOutcome;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIQueryPlanRegistry;
import io.github.paohaijiao.bi.query.registry.JQuickBIDataSourceRegistry;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIQueryExecutorTest {

    @Test
    void executionUsesCacheAndIsolatesTenants() {
        StubAdapter adapter = new StubAdapter(0L);
        JQuickBIQueryExecutor executor = executor(adapter, new CapturingAuditSink(), 1000L);
        JQuickQueryRequest request = JQuickBITestSupport.request();
        JQuickBIContext firstContext = JQuickBITestSupport.context("tenant-a");

        JQuickBIQueryOutcome first = executor.executeOutcome(
                request, firstContext, JQuickBITestSupport.permission());
        JQuickBIQueryOutcome second = executor.executeOutcome(
                request, firstContext, JQuickBITestSupport.permission());
        JQuickBIQueryOutcome otherTenant = executor.executeOutcome(
                request, JQuickBITestSupport.context("tenant-b"), JQuickBITestSupport.permission());

        assertEquals(2L, first.getMeta().getRowCount());
        assertFalse(first.getMeta().isCacheHit());
        assertTrue(second.getMeta().isCacheHit());
        assertEquals("query-1", first.getMeta().getQueryId());
        assertEquals("DATABASE", first.getMeta().getDataSourceType());
        assertEquals(2, adapter.calls);
        assertFalse(otherTenant.getMeta().isCacheHit());
    }

    @Test
    void slowQueryWritesSafeAuditRecord() {
        CapturingAuditSink sink = new CapturingAuditSink();
        JQuickBIQueryExecutor executor = executor(new StubAdapter(0L), sink, 0L);

        JQuickBIQueryOutcome outcome = executor.executeOutcome(
                JQuickBITestSupport.request(),
                JQuickBITestSupport.context("tenant-a"),
                JQuickBITestSupport.permission());

        assertEquals(1, sink.records.size());
        JQuickAuditRecord record = sink.records.get(0);
        assertEquals("QUERY_SLOW", record.getAction());
        assertEquals("query-1", record.getObject());
        assertEquals(2L, ((Number) record.getDetail().get("rowCount")).longValue());
        assertFalse(record.getDetail().containsKey("credential"));
        assertFalse(record.getDetail().containsKey("sql"));
        assertEquals(2L, outcome.getMeta().getRowCount());
    }

    @Test
    void timeoutInterruptsExecution() throws Exception {
        StubAdapter adapter = new StubAdapter(200L);
        JQuickBIQueryExecutor executor = executor(adapter, new CapturingAuditSink(), 1000L);
        JQuickQueryRequest request = JQuickBITestSupport.request();
        request.setTimeoutMillis(20L);

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> executor.executeOutcome(request, JQuickBITestSupport.context("tenant-a"),
                        JQuickBITestSupport.permission()));

        assertEquals(JQuickErrorCode.QUERY_TIMEOUT, error.getErrorCode());
        long deadline = System.currentTimeMillis() + 1000L;
        while (!adapter.interrupted && System.currentTimeMillis() < deadline) {
            Thread.sleep(5L);
        }
        assertTrue(adapter.interrupted);
    }

    @Test
    void missingPermissionIsRejectedBeforeExecution() {
        StubAdapter adapter = new StubAdapter(0L);
        JQuickBIQueryExecutor executor = executor(adapter, new CapturingAuditSink(), 1000L);

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> executor.execute(JQuickBITestSupport.request(),
                        JQuickBITestSupport.context("tenant-a")));

        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED, error.getErrorCode());
        assertEquals(0, adapter.calls);
    }

    private static JQuickBIQueryExecutor executor(StubAdapter adapter,
                                                  JQuickAuditSink auditSink,
                                                  long slowThresholdMillis) {
        JQuickDataSourceConfig config = JQuickBITestSupport.config(
                "ds-1", JQuickDataSourceType.DATABASE, "MYSQL", true);
        JQuickBIDataSourceRegistry sources =
                new JQuickBIDataSourceRegistry(Collections.singletonList(adapter));
        sources.register(config);
        JQuickBIQueryPlanRegistry plans = new JQuickBIQueryPlanRegistry();
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        plan.setConnectorType("MYSQL");
        plans.register(plan);
        return new JQuickBIQueryExecutor(sources, plans, new JQuickBIInMemoryQueryCache(),
                auditSink, slowThresholdMillis);
    }

    private static final class StubAdapter implements JQuickBIConnectorAdapter {

        private final long sleepMillis;
        private int calls;
        private volatile boolean interrupted;

        private StubAdapter(long sleepMillis) {
            this.sleepMillis = sleepMillis;
        }

        @Override
        public String getId() {
            return "test.stub";
        }

        @Override
        public boolean supports(JQuickDataSourceConfig config) {
            return true;
        }

        @Override
        public JQuickBIDataSet execute(JQuickBIConnectorRequest request,
                                       JQuickBIContext context,
                                       Map<String, Object> variables) {
            calls++;
            if (sleepMillis > 0) {
                try {
                    Thread.sleep(sleepMillis);
                } catch (InterruptedException error) {
                    interrupted = true;
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("interrupted", error);
                }
            }
            return JQuickBITestSupport.biDataSet("stub-" + calls);
        }

        @Override
        public JQuickBIDataSourceMetadata probe(JQuickDataSourceConfig config,
                                                JQuickBIContext context) {
            return new JQuickBIDataSourceMetadata(config.getId(), "MYSQL", true, "stub");
        }
    }

    private static final class CapturingAuditSink implements JQuickAuditSink {

        private final List<JQuickAuditRecord> records = new ArrayList<JQuickAuditRecord>();

        @Override
        public String getId() {
            return "test.audit";
        }

        @Override
        public void record(JQuickAuditRecord record) {
            records.add(record);
        }

        @Override
        public List<JQuickAuditRecord> query(Map<String, Object> criteria) {
            return Collections.unmodifiableList(records);
        }
    }
}
