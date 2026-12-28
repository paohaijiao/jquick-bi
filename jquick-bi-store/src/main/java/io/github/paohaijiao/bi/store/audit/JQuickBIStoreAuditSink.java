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
package io.github.paohaijiao.bi.store.audit;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentCodec;
import io.github.paohaijiao.bi.store.storage.JQuickStorageRegistry;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 审计落库实现。写入失败只记录告警，不阻断主流程。
 */
@Priority(100)
public final class JQuickBIStoreAuditSink implements JQuickAuditSink {

    public static final String ID = "bi-store-audit";

    public static final String NAMESPACE = "audit";

    private static final Logger LOGGER = Logger.getLogger(JQuickBIStoreAuditSink.class.getName());

    private final JQuickStorage storage;

    /**
     * 供 SPI 实例化。
     */
    public JQuickBIStoreAuditSink() {
        this(JQuickStorageRegistry.resolve());
    }

    /**
     * 使用指定存储创建审计落库实现。
     *
     * @param storage 审计存储
     */
    public JQuickBIStoreAuditSink(JQuickStorage storage) {
        if (storage == null) {
            throw new IllegalArgumentException("审计存储不能为 null");
        }
        this.storage = storage;
    }

    private static String text(Map<String, Object> criteria, String key) {
        if (criteria == null || !criteria.containsKey(key) || criteria.get(key) == null) {
            return null;
        }
        return String.valueOf(criteria.get(key));
    }

    private static long number(Map<String, Object> criteria, String key, long fallback) {
        String value = text(criteria, key);
        if (value == null) {
            return fallback;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean matches(String expected, String actual) {
        return expected == null || expected.equals(actual);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public void record(JQuickAuditRecord record) {
        if (record == null) {
            return;
        }
        try {
            JQuickAuditRecord safe = JQuickAuditSanitizer.sanitize(record);
            String key = safe.getTimestamp() + "-" + safe.getId();
            storage.save(NAMESPACE, key, JQuickDocumentCodec.toDocument(safe));
        } catch (RuntimeException failure) {
            LOGGER.log(Level.WARNING, "审计记录写入失败，已降级处理: " + failure.getMessage());
        }
    }

    @Override
    public List<JQuickAuditRecord> query(Map<String, Object> criteria) {
        try {
            String principal = text(criteria, "principal");
            String action = text(criteria, "action");
            String object = text(criteria, "object");
            String traceId = text(criteria, "traceId");
            long from = number(criteria, "from", Long.MIN_VALUE);
            long to = number(criteria, "to", Long.MAX_VALUE);
            List<JQuickAuditRecord> result = new ArrayList<JQuickAuditRecord>();
            for (String key : storage.list(NAMESPACE)) {
                Map<String, Object> document = storage.load(NAMESPACE, key);
                if (document == null) {
                    continue;
                }
                JQuickAuditRecord item = JQuickDocumentCodec.fromDocument(document, JQuickAuditRecord.class);
                if (!matches(principal, item.getPrincipal())
                        || !matches(action, item.getAction())
                        || !matches(object, item.getObject())
                        || !matches(traceId, item.getTraceId())) {
                    continue;
                }
                if (item.getTimestamp() < from || item.getTimestamp() > to) {
                    continue;
                }
                result.add(item);
            }
            Collections.sort(result, Comparator.comparingLong(JQuickAuditRecord::getTimestamp));
            return result;
        } catch (RuntimeException failure) {
            LOGGER.log(Level.WARNING, "审计记录查询失败，已返回空结果: " + failure.getMessage());
            return Collections.emptyList();
        }
    }
}
