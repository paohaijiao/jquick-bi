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
package io.github.paohaijiao.bi.data;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.data.document.JQuickBICanvasDocument;
import io.github.paohaijiao.bi.data.document.JQuickBIElementDocument;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 画布文档序列化测试。
 */
class JQuickBICanvasDocumentTest {

    @Test
    void documentRoundTripPreservesStructureAndBinding() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBICanvasElement element = JQuickBITestSupport.element("chart-1", 20, 30, 200, 100);
        element.setElementType(JQuickElementType.CHART);
        element.setBinding(new JQuickBIBinding("dataset-1", "amount", null,
                new JQuickBIExpression("${amount} + ${region}"),
                Collections.<String, Object>singletonMap("unit", "CNY")));
        element.getStyle().set("backgroundColor", "blue");
        element.setProperty("title", "订单金额");
        canvas.addElement(element);
        canvas.addInteractionRule(new JQuickBIInteractionRule(
                "rule-1", "filter-1", "chart-1", JQuickInteractionType.FILTER));
        canvas.publish(1000L);

        JQuickBICanvasDocument document = canvas.toDocument();
        String json = JQuickJsonUtils.toJson(document);
        JQuickBICanvasDocument restoredDocument = JQuickJsonUtils.fromJson(json, JQuickBICanvasDocument.class);
        JQuickBICanvas restored = JQuickBICanvas.fromDocument(restoredDocument);

        assertEquals("canvas-1", restored.getId());
        assertEquals(800, restored.getWidth());
        assertEquals(1, restored.getElements().size());
        assertEquals(1, restored.getInteractionConfig().getRules().size());
        assertEquals(JQuickElementType.CHART, restored.getElement("chart-1").getElementType());
        assertNotNull(restored.getElement("chart-1").getBinding());
        assertEquals("dataset-1", restored.getElement("chart-1").getBinding().getDataSetDefinitionId());
        assertEquals("${amount} + ${region}",
                restored.getElement("chart-1").getBinding().getExpression().getSource());
        assertEquals("blue", restored.getElement("chart-1").getStyle().get("backgroundColor"));
        assertEquals("订单金额", restored.getElement("chart-1").getProperties().get("title"));
        assertEquals(1, restoredDocument.getVersions().size());
    }

    @Test
    void elementDocumentConvertsToElement() {
        JQuickBICanvasElement source = JQuickBITestSupport.element("text-1", 1, 2, 30, 40);
        JQuickBIElementDocument document = JQuickBIElementDocument.fromElement(source);
        JQuickBICanvasElement restored = document.toElement();

        assertEquals("text-1", restored.getId());
        assertEquals(1, restored.getX());
        assertEquals(2, restored.getY());
        assertEquals(30, restored.getWidth());
        assertEquals(40, restored.getHeight());
    }

    @Test
    void nullDocumentIsRejected() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBICanvas.fromDocument(null)).getErrorCode());
    }
}
