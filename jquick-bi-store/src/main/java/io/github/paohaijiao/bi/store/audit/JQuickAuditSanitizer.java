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

import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;

import java.util.*;

/**
 * 审计记录脱敏。只保留必要字段，移除凭据、密码与完整查询串。
 */
public final class JQuickAuditSanitizer {

    public static final String REDACTED = "***";

    private static final int MAX_TEXT_LENGTH = 512;

    private static final Set<String> SENSITIVE_KEYS = new HashSet<String>(Arrays.asList(
            "password", "passwd", "pwd", "credential", "credentials", "token", "secret",
            "authorization", "cookie", "apikey", "api_key", "accesskey", "access_key",
            "privatekey", "private_key", "querystring", "query_string", "sql", "query"));

    private JQuickAuditSanitizer() {
    }

    /**
     * 生成可安全持久化的审计副本。
     *
     * @param source 原始记录
     * @return 脱敏后的记录
     */
    public static JQuickAuditRecord sanitize(JQuickAuditRecord source) {
        if (source == null) {
            return null;
        }
        JQuickAuditRecord result = new JQuickAuditRecord();
        result.setId(source.getId() == null || source.getId().trim().isEmpty() ? UUID.randomUUID().toString() : source.getId());
        result.setPrincipal(trim(source.getPrincipal()));
        result.setAction(source.getAction());
        result.setObject(trim(source.getObject()));
        result.setResult(trim(source.getResult()));
        result.setTimestamp(source.getTimestamp() == 0 ? System.currentTimeMillis() : source.getTimestamp());
        result.setTraceId(trim(source.getTraceId()));
        Map<String, Object> detail = new LinkedHashMap<String, Object>();
        if (source.getDetail() != null) {
            for (Map.Entry<String, Object> entry : source.getDetail().entrySet()) {
                detail.put(entry.getKey(), sanitizeValue(entry.getKey(), entry.getValue()));
            }
        }
        result.setDetail(detail);
        return result;
    }

    private static Object sanitizeValue(String key, Object value) {
        if (key != null && SENSITIVE_KEYS.contains(key.toLowerCase(Locale.ROOT))) {
            return REDACTED;
        }
        if (value instanceof Map<?, ?>) {
            Map<String, Object> result = new LinkedHashMap<String, Object>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                String childKey = String.valueOf(entry.getKey());
                result.put(childKey, sanitizeValue(childKey, entry.getValue()));
            }
            return result;
        }
        if (value instanceof Collection<?>) {
            List<Object> result = new java.util.ArrayList<Object>();
            for (Object item : (Collection<?>) value) {
                result.add(sanitizeValue(null, item));
            }
            return result;
        }
        if (value instanceof String) {
            return trim((String) value);
        }
        return value;
    }

    private static String trim(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= MAX_TEXT_LENGTH ? value : value.substring(0, MAX_TEXT_LENGTH);
    }
}
