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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentCodec;
import io.github.paohaijiao.bi.store.storage.JQuickJsonStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickAuditSinkTest {

    @TempDir
    Path tempDir;

    @Test
    void recordsAreSanitizedAndQueryable() {
        JQuickJsonStorage storage = new JQuickJsonStorage(tempDir.resolve("audit").toFile());
        JQuickBIStoreAuditSink sink = new JQuickBIStoreAuditSink(storage);

        JQuickAuditRecord first = record("a1", "alice", "canvas.save", "c1", "trace-1", 1000L);
        Map<String, Object> nested = new LinkedHashMap<String, Object>();
        nested.put("token", "bearer-secret");
        Map<String, Object> detail = new LinkedHashMap<String, Object>();
        detail.put("password", "plain-secret");
        detail.put("sql", "select * from sales");
        detail.put("nested", nested);
        first.setDetail(detail);
        sink.record(first);

        sink.record(record("a2", "alice", "canvas.publish", "c1", "trace-2", 2000L));
        sink.record(record("a3", "bob", "canvas.save", "c2", "trace-3", 3000L));

        assertEquals(3, sink.query(Collections.<String, Object>emptyMap()).size());
        assertEquals(2, sink.query(map("principal", "alice")).size());
        assertEquals(1, sink.query(map("action", "canvas.save", "object", "c1")).size());
        assertEquals(1, sink.query(map("traceId", "trace-2")).size());
        assertEquals(1, sink.query(map("from", "1500", "to", "2500")).size());

        JQuickAuditRecord stored = sink.query(map("traceId", "trace-1")).get(0);
        String json = JQuickDocumentCodec.toJson(JQuickDocumentCodec.toDocument(stored));
        assertFalse(json.contains("plain-secret"));
        assertFalse(json.contains("bearer-secret"));
        assertFalse(json.contains("select * from sales"));
        assertTrue(json.contains(JQuickAuditSanitizer.REDACTED));
    }

    @Test
    void writeFailureDoesNotBlockMainFlow() {
        JQuickBIStoreAuditSink sink = new JQuickBIStoreAuditSink(new FailingStorage());
        assertDoesNotThrow(() -> sink.record(record("a1", "alice", "query.run", "ds1", "t1", 1000L)));
        assertTrue(sink.query(Collections.<String, Object>emptyMap()).isEmpty());
    }

    private static JQuickAuditRecord record(String id, String principal, String action,
                                            String object, String traceId, long timestamp) {
        JQuickAuditRecord record = new JQuickAuditRecord();
        record.setId(id);
        record.setPrincipal(principal);
        record.setAction(action);
        record.setObject(object);
        record.setResult("success");
        record.setTraceId(traceId);
        record.setTimestamp(timestamp);
        return record;
    }

    private static Map<String, Object> map(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }

    private static final class FailingStorage implements JQuickStorage {

        @Override
        public String getBackendType() {
            return "failing";
        }

        @Override
        public void save(String namespace, String key, Map<String, Object> document) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "模拟写入失败");
        }

        @Override
        public Map<String, Object> load(String namespace, String key) {
            return null;
        }

        @Override
        public void delete(String namespace, String key) {
        }

        @Override
        public boolean exists(String namespace, String key) {
            return false;
        }

        @Override
        public List<String> list(String namespace) {
            return Collections.emptyList();
        }

        @Override
        public String backup() {
            return "{}";
        }

        @Override
        public void restore(String backup) {
        }
    }
}
