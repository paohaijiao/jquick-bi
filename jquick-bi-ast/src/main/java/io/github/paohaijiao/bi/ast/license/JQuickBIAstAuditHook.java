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
package io.github.paohaijiao.bi.ast.license;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickLicenseHook;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 把授权拦截写入审计通道。记录中不保存授权凭证。
 */
@Priority(100)
public class JQuickBIAstAuditHook implements JQuickLicenseHook {

    private static JQuickAuditRecord record(JQuickFeatureKey featureKey, JQuickBIContext context, String strategy) {
        JQuickAuditRecord record = new JQuickAuditRecord();
        record.setId(UUID.randomUUID().toString());
        record.setAction("AST_LICENSE_BLOCKED");
        record.setObject(featureKey == null ? "unknown" : featureKey.getKey());
        record.setResult("BLOCKED");
        record.setTimestamp(System.currentTimeMillis());
        record.setPrincipal(principal(context));
        record.setTraceId(context == null ? null : context.getTraceId());
        Map<String, Object> detail = new LinkedHashMap<String, Object>();
        detail.put("strategy", strategy == null ? "unspecified" : strategy);
        if (featureKey != null) {
            detail.put("tier", featureKey.getTier().name());
        }
        if (context != null && context.getTenantId() != null) {
            detail.put("tenant", context.getTenantId());
        }
        record.setDetail(detail);
        return record;
    }

    private static String principal(JQuickBIContext context) {
        if (context == null) {
            return null;
        }
        if (context.getUserId() != null) {
            return context.getUserId();
        }
        return context.getUserName();
    }

    @Override
    public String getId() {
        return "jquick-bi-ast-audit";
    }

    @Override
    public void onBlocked(JQuickFeatureKey featureKey, JQuickBIContext context, String strategy) {
        List<JQuickAuditSink> sinks = JQuickSpiRegistry.all(JQuickAuditSink.class);
        if (sinks.isEmpty()) {
            return;
        }
        JQuickAuditRecord record = record(featureKey, context, strategy);
        for (JQuickAuditSink sink : sinks) {
            try {
                sink.record(record);
            } catch (RuntimeException ignored) {
                // 审计写入失败不阻断页面输出。
            }
        }
    }
}
