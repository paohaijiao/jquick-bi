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
package io.github.paohaijiao.bi.core.context;

import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * BI 上下文与请求上下文的构建、复制与序列化测试。
 */
class JQuickContextTest {

    @Test
    void builderAppliesDefaultsAndExplicitValues() {
        JQuickBIContext context = JQuickBIContext.builder()
                .tenantId("tenant-a")
                .userId("user-1")
                .traceId("trace-1")
                .build();

        assertEquals("tenant-a", context.getTenantId());
        assertEquals("user-1", context.getUserId());
        assertEquals("zh_CN", context.getLocale());
        assertEquals("Asia/Shanghai", context.getTimeZone());
        assertEquals(30000L, context.getTimeoutMillis());
        assertNotNull(context.getTraceId());
    }

    @Test
    void withVariableCreatesIndependentCopy() {
        JQuickBIContext original = JQuickBIContext.builder().tenantId("tenant-a").build();
        JQuickBIContext copy = original.withVariable("region", "east");

        assertEquals("east", copy.getVariable("region"));
        assertEquals(null, original.getVariable("region"));
        assertThrows(UnsupportedOperationException.class, () -> copy.getVariables().put("x", 1));
    }

    @Test
    void requestContextTracksRequestMetadata() {
        JQuickRequestContext request = new JQuickRequestContext();
        request.setPath("/bi/canvas/1");
        request.setMethod("POST");
        request.setBiContext(JQuickBIContext.builder().tenantId("tenant-a").build());

        assertNotNull(request.getRequestId());
        assertEquals("/bi/canvas/1", request.getPath());
        assertEquals("tenant-a", request.getBiContext().getTenantId());
        assertFalse(request.elapsedMillis() < 0);
    }

    @Test
    void contextSurvivesJsonRoundTrip() {
        Map<String, Object> variables = new LinkedHashMap<String, Object>();
        variables.put("region", "east");
        JQuickBIContext source = JQuickBIContext.builder()
                .tenantId("tenant-a")
                .userId("user-1")
                .locale("en_US")
                .variables(variables)
                .build();

        JQuickBIContext restored = JQuickJsonUtils.fromJson(
                JQuickJsonUtils.toJson(source), JQuickBIContext.class);
        assertEquals("tenant-a", restored.getTenantId());
        assertEquals("en_US", restored.getLocale());
        assertEquals("east", restored.getVariable("region"));
    }
}
