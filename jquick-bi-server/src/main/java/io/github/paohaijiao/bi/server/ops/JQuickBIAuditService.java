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
package io.github.paohaijiao.bi.server.ops;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;

import java.util.*;

/**
 * 审计记录入口。优先写入已注册的审计 SPI，未注册时保留在进程内供运维端点查询。
 */
public class JQuickBIAuditService {

    private final List<JQuickAuditRecord> fallback = new ArrayList<JQuickAuditRecord>();

    private static Map<String, Object> sanitize(Map<String, Object> detail) {
        Map<String, Object> safe = new LinkedHashMap<String, Object>();
        if (detail == null) {
            return safe;
        }
        for (Map.Entry<String, Object> entry : detail.entrySet()) {
            String key = entry.getKey() == null ? "" : entry.getKey().toLowerCase(Locale.ROOT);
            if (key.contains("password") || key.contains("credential") || key.contains("token")) {
                continue;
            }
            safe.put(entry.getKey(), entry.getValue());
        }
        return safe;
    }

    /**
     * 记录一条审计信息。
     */
    public void record(String action, String object, String result, JQuickBIContext context, Map<String, Object> detail) {
        if (action == null || action.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "审计动作不能为空");
        }
        JQuickAuditRecord record = new JQuickAuditRecord();
        record.setId(UUID.randomUUID().toString());
        record.setAction(action);
        record.setObject(object);
        record.setResult(result);
        record.setTimestamp(System.currentTimeMillis());
        if (context != null) {
            record.setPrincipal(context.getUserId());
            record.setTraceId(context.getTraceId());
        }
        record.setDetail(sanitize(detail));
        JQuickAuditSink sink = JQuickSpiRegistry.highest(JQuickAuditSink.class).orElse(null);
        if (sink != null) {
            try {
                sink.record(record);
            } catch (RuntimeException ignored) {
                appendFallback(record);
            }
        } else {
            appendFallback(record);
        }
    }

    /**
     * 查询审计记录。优先查询 SPI，未注册时查询进程内记录。
     */
    public List<JQuickAuditRecord> query(Map<String, Object> criteria) {
        Map<String, Object> safe = criteria == null
                ? Collections.<String, Object>emptyMap() : criteria;
        JQuickAuditSink sink = JQuickSpiRegistry.highest(JQuickAuditSink.class).orElse(null);
        List<JQuickAuditRecord> source;
        if (sink != null) {
            try {
                source = sink.query(safe);
            } catch (RuntimeException failure) {
                source = fallbackRecords();
            }
        } else {
            source = fallbackRecords();
        }
        List<JQuickAuditRecord> result = new ArrayList<JQuickAuditRecord>();
        for (JQuickAuditRecord record : source) {
            if (matches(record, safe)) {
                result.add(record);
            }
        }
        return Collections.unmodifiableList(result);
    }

    private List<JQuickAuditRecord> fallbackRecords() {
        synchronized (fallback) {
            return new ArrayList<JQuickAuditRecord>(fallback);
        }
    }

    private void appendFallback(JQuickAuditRecord record) {
        synchronized (fallback) {
            fallback.add(record);
            if (fallback.size() > 1000) {
                fallback.remove(0);
            }
        }
    }

    private boolean matches(JQuickAuditRecord record, Map<String, Object> criteria) {
        for (Map.Entry<String, Object> entry : criteria.entrySet()) {
            String key = entry.getKey().toLowerCase(Locale.ROOT);
            Object expected = entry.getValue();
            Object actual;
            if ("principal".equals(key)) {
                actual = record.getPrincipal();
            } else if ("action".equals(key)) {
                actual = record.getAction();
            } else if ("object".equals(key)) {
                actual = record.getObject();
            } else if ("traceId".equals(key)) {
                actual = record.getTraceId();
            } else {
                continue;
            }
            if (expected == null ? actual != null : !expected.equals(actual)) {
                return false;
            }
        }
        return true;
    }
}
