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

package io.github.paohaijiao.bi.data.document;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.data.canvas.JQuickBIDataCanvasElementFactory;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JQuickBIDocumentRoundTripTest {

    @Test
    void bindingDocumentPreservesExpressionAndOptions() {
        Map<String, Object> options = new LinkedHashMap<String, Object>();
        options.put("format", "percent");
        options.put("precision", 2);
        JQuickBIBinding binding = new JQuickBIBinding("sales", "amount", "threshold", new JQuickBIExpression("amount * 2"), options);
        JQuickBIBindingDocument document = JQuickBIBindingDocument.fromBinding(binding);
        String json = JQuickJsonUtils.toJson(document);
        JQuickBIBindingDocument restored = JQuickJsonUtils.fromJson(json, JQuickBIBindingDocument.class);
        JQuickBIBinding actual = restored.toBinding();
        assertEquals("sales", actual.getDataSetDefinitionId());
        assertEquals("amount", actual.getField());
        assertEquals("threshold", actual.getParameterName());
        assertEquals("amount * 2", actual.getExpression().getSource());
        assertEquals("percent", actual.getOptions().get("format"));
        assertEquals("2", String.valueOf(actual.getOptions().get("precision")));
        assertThrows(UnsupportedOperationException.class, () -> actual.getOptions().put("other", "value"));
    }

    @Test
    void bindingDocumentTreatsBlankExpressionAsAbsent() {
        JQuickBIBindingDocument document = new JQuickBIBindingDocument();
        document.setExpressionSource("");
        document.setOptions(null);
        assertNull(document.toBinding().getExpression());
        assertTrue(document.toBinding().getOptions().isEmpty());
        assertNull(JQuickBIBindingDocument.fromBinding(null));
    }

    @Test
    void interactionRuleDocumentSurvivesJsonRoundTrip() {
        JQuickBIInteractionRule rule = new JQuickBIInteractionRule("rule-1", "chart-1", "table-1", JQuickInteractionType.FILTER);
        rule.setEvent("click");
        rule.setParamName("region");
        rule.setTargetParam("selectedRegion");
        rule.setEnabled(false);
        JQuickBIInteractionRuleDocument document = JQuickBIInteractionRuleDocument.fromRule(rule);
        JQuickBIInteractionRuleDocument restored = JQuickJsonUtils.fromJson(JQuickJsonUtils.toJson(document), JQuickBIInteractionRuleDocument.class);
        JQuickBIInteractionRule actual = restored.toRule();
        assertEquals("rule-1", actual.getId());
        assertEquals("chart-1", actual.getSourceId());
        assertEquals("table-1", actual.getTargetId());
        assertEquals(JQuickInteractionType.FILTER, actual.getType());
        assertEquals("click", actual.getEvent());
        assertEquals("region", actual.getParamName());
        assertEquals("selectedRegion", actual.getTargetParam());
        assertFalse(actual.isEnabled());
    }

    @Test
    void elementDocumentRestoresGeometryBindingAndStyle() {
        JQuickBICanvasElement element = new JQuickBICanvasElement("text-1", JQuickElementType.TEXT, 12, 34, 200, 80, 5);
        element.setVisible(false);
        element.setLocked(true);
        element.setParentId("group-1");
        JQuickBIBinding binding = new JQuickBIBinding("sales", "amount");
        binding.setOptions(Collections.<String, Object>singletonMap("align", "right"));
        element.setBinding(binding);
        Map<String, Object> style = new LinkedHashMap<String, Object>();
        style.put("color", "#333333");
        Map<String, Object> properties = new LinkedHashMap<String, Object>();
        properties.put("text", "销售额");
        element.setStyle(new io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration(style));
        element.setProperties(properties);

        JQuickBIElementDocument document = JQuickBIElementDocument.fromElement(element);
        JQuickBIElementDocument restored = JQuickJsonUtils.fromJson(JQuickJsonUtils.toJson(document), JQuickBIElementDocument.class);
        JQuickBICanvasElement actual = restored.toElement();

        assertEquals("text-1", actual.getId());
        assertEquals(JQuickElementType.TEXT, actual.getElementType());
        assertEquals(12, actual.getX());
        assertEquals(34, actual.getY());
        assertEquals(200, actual.getWidth());
        assertEquals(80, actual.getHeight());
        assertEquals(5, actual.getzIndex());
        assertFalse(actual.isVisible());
        assertTrue(actual.isLocked());
        assertEquals("group-1", actual.getParentId());
        assertEquals("sales", actual.getBinding().getDataSetDefinitionId());
        assertEquals("#333333", actual.getStyle().getProperties().get("color"));
        assertEquals("销售额", actual.getProperties().get("text"));
    }

    @Test
    void canvasElementFactoryBuildsElementsAndRejectsIncompleteSpecs() {
        JQuickBIDataCanvasElementFactory factory = new JQuickBIDataCanvasElementFactory();
        assertEquals("jquick-data-canvas-element-factory", factory.getId());
        Map<String, Object> spec = new LinkedHashMap<String, Object>();
        spec.put("id", "chart-2");
        spec.put("elementType", "CHART");
        spec.put("x", 10);
        spec.put("y", 20);
        spec.put("width", 300);
        spec.put("height", 200);
        JQuickBICanvasElement element = (JQuickBICanvasElement) factory.create(spec);
        assertEquals("chart-2", element.getId());
        assertEquals(JQuickElementType.CHART, element.getElementType());
        assertEquals(300, element.getWidth());
        JQuickBIException empty = assertThrows(JQuickBIException.class, () -> factory.create(null));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, empty.getErrorCode());
        assertEquals(JQuickErrorCode.EDIT_COMMAND_INVALID, assertThrows(JQuickBIException.class,
                        () -> factory.create(Collections.<String, Object>singletonMap("id", "chart-3")))
                        .getErrorCode());
    }
}
