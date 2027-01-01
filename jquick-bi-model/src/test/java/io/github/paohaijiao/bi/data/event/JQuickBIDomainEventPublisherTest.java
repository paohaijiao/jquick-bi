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
import io.github.paohaijiao.bi.core.event.JQuickDomainEventListener;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JQuickBIDomainEventPublisherTest {

    @Test
    void pendingEventsAreDispatchedAndCleared() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("e1", 10, 10, 20, 20));
        canvas.moveElement("e1", 20, 20);
        canvas.publish(123456L);
        final CollectingListener listener = new CollectingListener();
        JQuickBIDomainEventPublisher publisher = new JQuickBIDomainEventPublisher() {
            @Override
            public List<JQuickDomainEventListener> listeners() {return Collections.<JQuickDomainEventListener>singletonList(listener);}
        };
        assertEquals(3, publisher.publishPending(canvas));
        assertEquals(3, listener.events.size());
        assertEquals(JQuickBIDomainEventType.ELEMENT_ADDED.getValue(), listener.events.get(0).getEventType());
        assertEquals(JQuickBIDomainEventType.CANVAS_PUBLISHED.getValue(), listener.events.get(2).getEventType());
        assertTrue(canvas.drainEvents().isEmpty());
    }

    @Test
    void listenersAreLoadedFromSpiRegistration() {
        JQuickBITestDomainEventListener.RECEIVED.clear();
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("e1", 0, 0, 10, 10));
        JQuickBIDomainEventPublisher publisher = new JQuickBIDomainEventPublisher();
        assertTrue(publisher.listeners().stream().anyMatch(listener -> listener instanceof JQuickBITestDomainEventListener));
        assertTrue(publisher.publishPending(canvas) > 0);
        assertEquals(1, JQuickBITestDomainEventListener.RECEIVED.size());
        assertNotNull(JQuickBITestDomainEventListener.RECEIVED.get(0).getPayload().get("canvasId"));
    }

    @Test
    void eventDocumentKeepsAuditFields() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("e1", 0, 0, 10, 10));
        JQuickDomainEvent source = canvas.drainEvents().get(0);
        source.setPrincipalId("user-1");
        source.setTraceId("trace-1");
        JQuickBIDomainEventDocument document = JQuickBIDomainEventDocument.fromEvent(source);
        String json = JQuickJsonUtils.toJson(document);
        JQuickBIDomainEventDocument restored = JQuickJsonUtils.fromJson(json, JQuickBIDomainEventDocument.class);
        JQuickDomainEvent event = restored.toEvent();
        assertEquals(source.getId(), event.getId());
        assertEquals(source.getEventType(), event.getEventType());
        assertEquals("user-1", event.getPrincipalId());
        assertEquals("trace-1", event.getTraceId());
        assertEquals(source.getPayload().get("elementId"), event.getPayload().get("elementId"));
    }

    private static final class CollectingListener implements JQuickDomainEventListener {

        private final List<JQuickDomainEvent> events = new ArrayList<JQuickDomainEvent>();

        @Override
        public boolean supports(String eventType) {
            return eventType != null && eventType.startsWith("canvas.");
        }

        @Override
        public void onEvent(JQuickDomainEvent event) {
            events.add(event);
        }
    }
}
