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

package io.github.paohaijiao.bi.core.event;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/core/event 包级业务测试：事件校验、负载隔离、序列化与监听分发。
 */
class EventPackageTest {

    /**
     * 校验事件类型不能为空。
     */
    @Test
    void eventTypeIsRequired() {
        JQuickDomainEvent event = new JQuickDomainEvent();
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> event.setEventType(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> event.setEventType("   ")).getErrorCode());
        event.setEventType("canvas.element.added");
        assertEquals("canvas.element.added", event.getEventType());
    }

    /**
     * 校验事件负载做防御性拷贝并返回只读视图。
     */
    @Test
    void payloadIsDefensivelyCopiedAndReadOnly() {
        JQuickDomainEvent event = new JQuickDomainEvent();
        assertTrue(event.getPayload().isEmpty());

        Map<String, Object> source = new LinkedHashMap<String, Object>();
        source.put("elementId", "e1");
        event.setPayload(source);
        source.put("elementId", "tampered");
        assertEquals("e1", event.getPayload().get("elementId"));
        assertThrows(UnsupportedOperationException.class, () -> event.getPayload().put("extra", 1));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> event.setPayload(null)).getErrorCode());
    }

    /**
     * 校验审计与追踪字段经 JSON 往返后保持一致。
     */
    @Test
    void auditFieldsSurviveJsonRoundTrip() {
        JQuickDomainEvent event = new JQuickDomainEvent();
        event.setId("event-1");
        event.setEventType("canvas.published");
        event.setSource("canvas:c1");
        event.setPrincipalId("user-1");
        event.setTraceId("trace-1");
        event.setTimestamp(1760000000000L);
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("version", 3);
        payload.put("canvasId", "c1");
        event.setPayload(payload);
        JQuickDomainEvent restored = JQuickJsonUtils.fromJson(JQuickJsonUtils.toJson(event), JQuickDomainEvent.class);
        assertEquals("event-1", restored.getId());
        assertEquals("canvas.published", restored.getEventType());
        assertEquals("canvas:c1", restored.getSource());
        assertEquals("user-1", restored.getPrincipalId());
        assertEquals("trace-1", restored.getTraceId());
        assertEquals(1760000000000L, restored.getTimestamp());
        assertEquals(3, ((Number) restored.getPayload().get("version")).intValue());
        assertEquals("c1", restored.getPayload().get("canvasId"));
    }

    /**
     * 校验监听器默认 supports 语义与 onEvent 回调。
     */
    @Test
    void listenerDefaultSupportsAndCallback() {
        final Map<String, Object> received = new LinkedHashMap<String, Object>();
        JQuickDomainEventListener listener = new JQuickDomainEventListener() {
            @Override
            public void onEvent(JQuickDomainEvent event) {
                received.put(event.getEventType(), event.getPayload().get("elementId"));
            }
        };
        assertFalse(listener.supports(null));
        assertTrue(listener.supports("canvas.element.added"));
        JQuickDomainEvent event = new JQuickDomainEvent();
        event.setEventType("canvas.element.added");
        event.setPayload(Collections.<String, Object>singletonMap("elementId", "e1"));
        listener.onEvent(event);
        assertEquals("e1", received.get("canvas.element.added"));
    }

}
