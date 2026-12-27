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
package io.github.paohaijiao.bi.query.exec;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.query.JQuickQueryResultMeta;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 慢查询告警与审计。输出中不包含凭据和完整查询字符串。
 */
public final class JQuickBISlowQueryMonitor {

    private static final Logger LOGGER = Logger.getLogger(JQuickBISlowQueryMonitor.class.getName());

    private JQuickBISlowQueryMonitor() {
    }

    public static void record(JQuickAuditSink sink, JQuickQueryResultMeta meta, JQuickBIContext context, String dataSourceType) {
        if (meta == null) {
            return;
        }
        String message = "慢查询 queryId=" + meta.getQueryId()
                + ", dataSource=" + dataSourceType
                + ", rows=" + meta.getRowCount()
                + ", elapsedMillis=" + meta.getElapsedMillis()
                + ", cacheHit=" + meta.isCacheHit();
        LOGGER.log(Level.WARNING, message);
        if (sink == null) {
            return;
        }
        JQuickAuditRecord record = new JQuickAuditRecord();
        record.setId(UUID.randomUUID().toString());
        record.setPrincipal(context == null ? null : context.getUserId());
        record.setAction("QUERY_SLOW");
        record.setObject(meta.getQueryId());
        record.setResult("SLOW");
        record.setTimestamp(System.currentTimeMillis());
        record.setTraceId(context == null ? null : context.getTraceId());
        Map<String, Object> detail = new LinkedHashMap<String, Object>();
        detail.put("dataSourceType", dataSourceType);
        detail.put("rowCount", meta.getRowCount());
        detail.put("elapsedMillis", meta.getElapsedMillis());
        detail.put("cacheHit", meta.isCacheHit());
        record.setDetail(detail);
        try {
            sink.record(record);
        } catch (RuntimeException error) {
            LOGGER.log(Level.WARNING, "慢查询审计写入失败: " + error.getClass().getSimpleName());
        }
    }
}
