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
package io.github.paohaijiao.bi.server;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.ops.JQuickScheduledTask;
import io.github.paohaijiao.bi.core.ops.JQuickTaskStatus;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.handler.JQuickOpsHandler;
import io.github.paohaijiao.bi.server.ops.JQuickBIAuditService;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.ops.JQuickBIScheduler;
import io.github.paohaijiao.bi.server.ops.JQuickBIShareTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JQuickOpsTest {

    private static JQuickScheduledTask task(String id, String handlerKey) {
        JQuickScheduledTask task = new JQuickScheduledTask();
        task.setId(id);
        task.setName(id);
        task.setCron("0 0 1 * * ?");
        task.setHandlerKey(handlerKey);
        Map<String, Object> params = JQuickBITestSupport.map("fixedDelayMillis", 3600000L);
        task.setParams(params);
        return task;
    }

    @BeforeEach
    void clearAuditRecords() {
        JQuickBITestAuditSink.RECORDS.clear();
    }

    @Test
    void healthMetricsAndAuditEndpointsAreAvailable() {
        JQuickBIMetrics metrics = new JQuickBIMetrics();
        metrics.recordRequest(true);
        metrics.recordRender(2000000L);
        JQuickBIAuditService audit = new JQuickBIAuditService();
        audit.record("canvas.save", "canvas-1", "success", JQuickBITestSupport.context(),
                JQuickBITestSupport.map("password", "secret", "path", "/bi/canvas/canvas-1"));

        List<JQuickAuditRecord> records = audit.query(
                JQuickBITestSupport.map("action", "canvas.save"));
        assertEquals(1, records.size());
        assertFalse(records.get(0).getDetail().containsKey("password"));
        assertTrue(records.get(0).getDetail().containsKey("path"));

        JQuickBIScheduler scheduler = new JQuickBIScheduler(audit);
        try {
            JQuickOpsHandler handler = new JQuickOpsHandler(metrics, audit,
                    scheduler, new JQuickBIShareTokenService());

            JQuickHttpResponse health = handler.handle(JQuickBITestSupport.request("GET", "/health"));
            assertEquals(200, health.getStatus());
            assertTrue(health.bodyAsString().contains("UP"));

            JQuickHttpResponse snapshot = handler.handle(JQuickBITestSupport.request("GET", "/metrics"));
            assertTrue(snapshot.bodyAsString().contains("\"requests\":1"));

            JQuickHttpRequest auditRequest = JQuickBITestSupport.request("GET", "/audit?action=canvas.save");
            auditRequest.setPath("/audit");
            java.util.Map<String, String> criteria = new java.util.LinkedHashMap<String, String>();
            criteria.put("action", "canvas.save");
            auditRequest.setQuery(criteria);
            JQuickHttpResponse auditResponse = handler.handle(auditRequest);
            assertTrue(auditResponse.bodyAsString().contains("canvas.save"),
                    "audit response: " + auditResponse.bodyAsString());
        } finally {
            scheduler.shutdown();
        }
    }

    @Test
    void schedulerRegistersTriggersAndRecordsFailures() {
        JQuickBIAuditService audit = new JQuickBIAuditService();
        JQuickBIScheduler scheduler = new JQuickBIScheduler(audit);
        try {
            scheduler.registerHandler("ok", task -> {
            });
            scheduler.registerHandler("fail", task -> {
                throw new IllegalStateException("boom");
            });

            JQuickScheduledTask success = task("success", "ok");
            scheduler.register(success);
            assertEquals(JQuickTaskStatus.NEW, scheduler.status("success").getStatus());
            scheduler.trigger("success");
            assertEquals(JQuickTaskStatus.SUCCESS, scheduler.status("success").getStatus());
            assertTrue(scheduler.status("success").getLastRunAt() > 0L);
            assertEquals(1, scheduler.list().size());

            scheduler.register(task("failure", "fail"));
            assertThrows(JQuickBIException.class, () -> scheduler.trigger("failure"));
            assertEquals(JQuickTaskStatus.FAILED, scheduler.status("failure").getStatus());

            List<JQuickAuditRecord> failures = audit.query(
                    JQuickBITestSupport.map("action", "schedule.failed"));
            assertEquals(1, failures.size());
            assertEquals("failure", failures.get(0).getObject());
        } finally {
            scheduler.shutdown();
        }
    }

    @Test
    void unknownTaskFailsFast() {
        JQuickBIScheduler scheduler = new JQuickBIScheduler();
        try {
            assertThrows(JQuickBIException.class, () -> scheduler.trigger("missing"));
        } finally {
            scheduler.shutdown();
        }
    }
}
