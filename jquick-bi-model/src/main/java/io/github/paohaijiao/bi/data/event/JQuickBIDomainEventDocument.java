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
package io.github.paohaijiao.bi.data.event;

import io.github.paohaijiao.bi.core.event.JQuickDomainEvent;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 领域事件的持久化表示。供 store 审计落库与 server 埋点传输。
 */
@Data
public class JQuickBIDomainEventDocument {

    private String id;

    private String eventType;

    private String source;

    private String principalId;

    private String traceId;

    private long timestamp;

    private Map<String, Object> payload = new LinkedHashMap<String, Object>();

    public JQuickBIDomainEventDocument() {
    }

    public static JQuickBIDomainEventDocument fromEvent(JQuickDomainEvent event) {
        if (event == null) {
            return null;
        }
        JQuickBIDomainEventDocument document = new JQuickBIDomainEventDocument();
        document.id = event.getId();
        document.eventType = event.getEventType();
        document.source = event.getSource();
        document.principalId = event.getPrincipalId();
        document.traceId = event.getTraceId();
        document.timestamp = event.getTimestamp();
        document.payload = new LinkedHashMap<String, Object>(event.getPayload());
        return document;
    }

    public JQuickDomainEvent toEvent() {
        JQuickDomainEvent event = new JQuickDomainEvent();
        event.setId(id);
        event.setEventType(eventType);
        event.setSource(source);
        event.setPrincipalId(principalId);
        event.setTraceId(traceId);
        event.setTimestamp(timestamp);
        event.setPayload(payload);
        return event;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(payload);
    }
}
