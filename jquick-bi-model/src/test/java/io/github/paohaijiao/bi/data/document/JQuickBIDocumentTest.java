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
package io.github.paohaijiao.bi.data.document;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JQuickBIDocumentTest {

    @Test
    void canvasDocumentJsonRoundTripKeepsStructureAndMetadata() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.setAuthor("alice");
        canvas.setCreatedAt(1000L);
        canvas.setUpdatedAt(2000L);
        canvas.setMetadataValue("source", "designer");
        JQuickBICanvasElement chart = JQuickBITestSupport.element("chart", 10, 20, 300, 200);
        JQuickBinding binding = new JQuickBIBinding("sales", "amount", "region", new JQuickBIExpression("${amount} * 2"), Collections.<String, Object>singletonMap("format", "#,##0.00"));
        chart.setBinding(binding);
        JQuickBICanvasElement table = JQuickBITestSupport.element("table", 330, 20, 400, 200);
        canvas.addElement(chart);
        canvas.addElement(table);
        canvas.addInteractionRule(new JQuickBIInteractionRule("rule-1", "chart", "table", JQuickInteractionType.FILTER));
        canvas.publish(5000L);

        JQuickBICanvasDocument document = canvas.toDocument();
        assertEquals("alice", document.getAuthor());
        assertEquals(1000L, document.getCreatedAt());
        assertTrue(document.getUpdatedAt() >= 2000L);
        assertEquals(1, document.getVersions().size());
        assertEquals("alice", document.getVersions().get(0).getAuthor());

        String json = JQuickJsonUtils.toJson(document);
        JQuickBICanvasDocument restoredDocument = JQuickJsonUtils.fromJson(json, JQuickBICanvasDocument.class);
        JQuickBICanvas restored = JQuickBICanvas.fromDocument(restoredDocument);

        assertEquals(canvas.getId(), restored.getId());
        assertEquals(canvas.getVersion(), restored.getVersion());
        assertEquals(canvas.getPublishStatus(), restored.getPublishStatus());
        assertEquals(canvas.getPublishedAt(), restored.getPublishedAt());
        assertEquals("alice", restored.getAuthor());
        assertEquals(document.getCreatedAt(), restored.getCreatedAt());
        assertEquals(document.getUpdatedAt(), restored.getUpdatedAt());
        assertEquals("designer", restored.getMetadata().get("source"));
        assertEquals(2, restored.getElements().size());
        assertEquals(1, restored.getInteractionConfig().getRules().size());

        JQuickBinding restoredBinding = restored.getElement("chart").getBinding();
        assertNotNull(restoredBinding);
        assertEquals("sales", restoredBinding.getDataSetDefinitionId());
        assertEquals("amount", restoredBinding.getField());
        assertEquals("${amount} * 2", restoredBinding.getExpression().getSource());
        assertEquals("#,##0.00", restoredBinding.getOptions().get("format"));
        assertEquals(1, restored.toDocument().getVersions().size());
        assertTrue(restored.toDocument().getVersions().get(0).getElements().size() == 2);
    }
}
