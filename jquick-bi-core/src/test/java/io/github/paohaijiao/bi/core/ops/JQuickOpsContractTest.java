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
package io.github.paohaijiao.bi.core.ops;

import io.github.paohaijiao.bi.core.event.JQuickDomainEvent;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickAuditSink;
import io.github.paohaijiao.bi.core.spi.JQuickScheduler;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 调度、审计、分享与全局配置测试。
 */
class JQuickOpsContractTest {

    @Test
    void schedulerRegistersTriggersAndReportsStatus() {
        JQuickScheduler scheduler = new StubScheduler();
        JQuickScheduledTask task = task();

        scheduler.register(task);
        assertEquals(JQuickTaskStatus.NEW, scheduler.status("task-1").getStatus());
        scheduler.trigger("task-1");
        assertEquals(JQuickTaskStatus.SUCCESS, scheduler.status("task-1").getStatus());
        assertEquals(1, scheduler.list().size());

        scheduler.unregister("task-1");
        assertEquals(null, scheduler.status("task-1"));
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> scheduler.trigger("missing")).getErrorCode());
    }

    @Test
    void auditSinkRecordsAndQueriesWithoutSensitiveFields() {
        JQuickAuditSink sink = new StubAuditSink();
        JQuickAuditRecord record = new JQuickAuditRecord();
        record.setId("audit-1");
        record.setPrincipal("user-1");
        record.setAction("canvas.publish");
        record.setObject("canvas-1");
        record.setResult("SUCCESS");
        record.setTraceId("trace-1");
        record.setTimestamp(1765000000000L);

        sink.record(record);
        Map<String, Object> criteria = new LinkedHashMap<String, Object>();
        criteria.put("traceId", "trace-1");
        List<JQuickAuditRecord> found = sink.query(criteria);
        assertEquals(1, found.size());
        assertEquals("canvas.publish", found.get(0).getAction());
        assertFalse(found.get(0).getDetail().containsKey("password"));
    }

    @Test
    void shareTokenValidityRespectsExpiryAndRevocation() {
        JQuickShareToken token = new JQuickShareToken();
        token.setToken("token-1");
        token.setCanvasId("canvas-1");
        token.setCreatedAt(System.currentTimeMillis() - 1000L);
        token.setExpiresAt(System.currentTimeMillis() + 60000L);
        assertTrue(token.isValid());

        token.setRevoked(true);
        assertFalse(token.isValid());
        token.setRevoked(false);
        token.setExpiresAt(System.currentTimeMillis() - 1000L);
        assertFalse(token.isValid());
    }

    @Test
    void globalConfigOrganizesSectionsAndItems() {
        JQuickGlobalConfig config = new JQuickGlobalConfig();
        config.put(JQuickGlobalConfig.SECTION_SERVER, "port", 8080);
        config.put(JQuickGlobalConfig.SECTION_STORAGE, "backend", "json");

        assertEquals(8080, config.get(JQuickGlobalConfig.SECTION_SERVER, "port"));
        assertTrue(config.hasSection(JQuickGlobalConfig.SECTION_STORAGE));
        assertThrows(UnsupportedOperationException.class,
                () -> config.getSection(JQuickGlobalConfig.SECTION_SERVER).put("port", 9090));
    }

    @Test
    void subscriptionAndDomainEventSurviveJsonRoundTrip() {
        JQuickReportSubscription subscription = new JQuickReportSubscription();
        subscription.setId("sub-1");
        subscription.setReportId("report-1");
        subscription.setRecipients(Collections.singletonList("user-1"));
        subscription.setEnabled(true);
        JQuickReportSubscription restored = JQuickJsonUtils.fromJson(
                JQuickJsonUtils.toJson(subscription), JQuickReportSubscription.class);
        assertEquals("report-1", restored.getReportId());
        assertEquals("user-1", restored.getRecipients().get(0));

        JQuickDomainEvent event = new JQuickDomainEvent();
        event.setId("event-1");
        event.setEventType("canvas.updated");
        event.setTraceId("trace-1");
        event.setPayload(Collections.<String, Object>singletonMap("version", 3));
        JQuickDomainEvent restoredEvent = JQuickJsonUtils.fromJson(
                JQuickJsonUtils.toJson(event), JQuickDomainEvent.class);
        assertEquals("canvas.updated", restoredEvent.getEventType());
        assertEquals(3, ((Number) restoredEvent.getPayload().get("version")).intValue());
    }

    private static JQuickScheduledTask task() {
        JQuickScheduledTask task = new JQuickScheduledTask();
        task.setId("task-1");
        task.setCron("0 0/5 * * * ?");
        task.setHandlerKey("cache.refresh");
        return task;
    }

    private static class StubScheduler implements JQuickScheduler {

        private final Map<String, JQuickScheduledTask> tasks = new LinkedHashMap<String, JQuickScheduledTask>();

        @Override
        public void register(JQuickScheduledTask task) {
            tasks.put(task.getId(), task);
        }

        @Override
        public void unregister(String taskId) {
            tasks.remove(taskId);
        }

        @Override
        public void trigger(String taskId) {
            JQuickScheduledTask task = tasks.get(taskId);
            if (task == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "任务不存在: " + taskId);
            }
            task.setStatus(JQuickTaskStatus.SUCCESS);
        }

        @Override
        public JQuickScheduledTask status(String taskId) {
            return tasks.get(taskId);
        }

        @Override
        public List<JQuickScheduledTask> list() {
            return new ArrayList<JQuickScheduledTask>(tasks.values());
        }
    }

    private static class StubAuditSink implements JQuickAuditSink {

        private final List<JQuickAuditRecord> records = new ArrayList<JQuickAuditRecord>();

        @Override
        public String getId() {
            return "stub";
        }

        @Override
        public void record(JQuickAuditRecord record) {
            records.add(record);
        }

        @Override
        public List<JQuickAuditRecord> query(Map<String, Object> criteria) {
            String traceId = criteria == null ? null : (String) criteria.get("traceId");
            List<JQuickAuditRecord> result = new ArrayList<JQuickAuditRecord>();
            for (JQuickAuditRecord record : records) {
                if (traceId == null || traceId.equals(record.getTraceId())) {
                    result.add(record);
                }
            }
            return result;
        }
    }
}
