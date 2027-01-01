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
package io.github.paohaijiao.bi.designer;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.designer.client.JQuickBIDesignerResource;
import io.github.paohaijiao.bi.designer.client.JQuickBIDesignerResources;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandStack;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditSubmitter;
import io.github.paohaijiao.bi.designer.dispatch.JQuickBIEditCommandDispatcher;
import io.github.paohaijiao.bi.designer.dispatch.JQuickBIEditInteractionHandler;
import io.github.paohaijiao.bi.designer.draft.JQuickBIDraftStore;
import io.github.paohaijiao.bi.designer.material.JQuickBIMaterial;
import io.github.paohaijiao.bi.designer.material.JQuickBIDesignerMaterials;
import io.github.paohaijiao.bi.designer.support.JQuickBITestCanvas;
import io.github.paohaijiao.bi.designer.support.JQuickBITestElement;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 授权过滤、交互分发、草稿保存与客户端资源测试。
 */
public class JQuickBIDesignerSecurityTest {

    @Test
    public void materialPanelFiltersUnauthorizedElements() {
        JQuickBIContext context = JQuickBIContext.builder().build();
        List<String> ids = new ArrayList<String>();
        for (JQuickBIMaterial material : JQuickBIDesignerMaterials.allowed(context)) {
            ids.add(material.getId());
        }
        assertTrue(ids.contains("element.text"));
        assertTrue(ids.contains("chart.LINE"));
        assertFalse(ids.contains("element.paid"));
    }

    @Test
    public void dispatcherRejectsUnauthorizedAndDangerousValues() {
        JQuickBITestCanvas canvas = baseCanvas();
        JQuickBIContext context = JQuickBIContext.builder().build();
        Map<String, Object> spec = createdSpec("paid-new");
        spec.put("tag", "paid");
        Map<String, Object> after = new LinkedHashMap<String, Object>();
        after.put(JQuickBIEditCommandFactory.ELEMENT_SPEC, spec);
        JQuickEditCommand paid = JQuickBIEditCommandFactory.create(
                "c1", "paid-new", JQuickEditCommandType.CREATE,
                Collections.<String, Object>emptyMap(), after, "u1", canvas.getVersion());
        assertThrows(JQuickBIException.class,
                () -> JQuickBIEditCommandDispatcher.execute(paid, canvas, context));

        Map<String, Object> unsafe = new LinkedHashMap<String, Object>();
        unsafe.put("x", "<script>alert(1)</script>");
        JQuickEditCommand dangerous = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), unsafe, "u1", canvas.getVersion());
        assertThrows(JQuickBIException.class,
                () -> JQuickBIEditCommandDispatcher.execute(dangerous, canvas, context));
    }

    @Test
    public void editInteractionHandlerExecutesOnServerSide() {
        JQuickBITestCanvas canvas = baseCanvas();
        JQuickBIContext context = JQuickBIContext.builder()
                .attributes(Collections.<String, Object>singletonMap("canvas", canvas))
                .build();
        Map<String, Object> after = new LinkedHashMap<String, Object>();
        after.put("x", 120);
        after.put("y", 130);
        JQuickEditCommand command = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), after, "u1", canvas.getVersion());
        JQuickInteraction interaction = JQuickBIEditCommandFactory.toInteraction(command, context);
        JQuickInteractionResult result = new JQuickBIEditInteractionHandler().handle(interaction, context);
        assertEquals(JQuickInteractionStatus.SUCCESS, result.getStatus());
        assertEquals(120, canvas.getElement("a").getX());
        assertEquals(canvas.getVersion(), result.getStateUpdates().get("canvasVersion"));
        assertNotNull(result.getTraceId());
    }

    @Test
    public void draftStoreRestoresCommandStack() {
        JQuickBITestCanvas canvas = baseCanvas();
        JQuickBIContext context = JQuickBIContext.builder().build();
        JQuickBIEditCommandStack stack = stack(canvas, context);
        Map<String, Object> after = new LinkedHashMap<String, Object>();
        after.put("x", 120);
        after.put("y", 130);
        JQuickEditCommand command = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), after, "u1", canvas.getVersion());
        JQuickEditCommand executed = stack.execute(command);
        JQuickBIDraftStore.save("c1", "u1", stack);
        JQuickBIEditCommandStack restored = JQuickBIDraftStore.load("c1", "u1", submitter(canvas, context));
        assertNotNull(restored);
        assertTrue(restored.canUndo());
        assertEquals(1, restored.undoSize());
        assertEquals(executed.getId(), restored.toDocument().getUndo().get(0).getId());
        JQuickBIDraftStore.remove("c1", "u1");
        assertEquals(null, JQuickBIDraftStore.load("c1", "u1", submitter(canvas, context)));
    }

    @Test
    public void clientScriptUsesSafePatchingAndHeaders() {
        String script = JQuickBIDesignerResources.script();
        assertTrue(script.contains("escapeHtml"));
        assertTrue(script.contains("createTextNode"));
        assertTrue(script.contains("X-CSRF-Token"));
        assertFalse(script.contains("innerHTML ="));
        List<JQuickBIDesignerResource> resources = JQuickBIDesignerResources.manifest();
        assertEquals(1, resources.size());
        JQuickBIDesignerResource resource = resources.get(0);
        assertEquals(JQuickBIDesignerResources.SCRIPT_PATH, resource.getPath());
        assertEquals("form-post", resource.getFallback());
    }

    private static JQuickBITestCanvas baseCanvas() {
        JQuickBITestCanvas canvas = new JQuickBITestCanvas("c1");
        JQuickBITestElement element = new JQuickBITestElement("a", JQuickElementType.TEXT);
        element.setX(10);
        element.setY(20);
        element.setWidth(100);
        element.setHeight(60);
        canvas.addElement(element);
        return canvas;
    }

    private static JQuickBIEditCommandStack stack(JQuickBITestCanvas canvas,
                                                   JQuickBIContext context) {
        return new JQuickBIEditCommandStack(submitter(canvas, context), 10);
    }

    private static JQuickBIEditSubmitter submitter(JQuickBITestCanvas canvas,
                                                   JQuickBIContext context) {
        return new JQuickBIEditSubmitter() {
            @Override
            public long currentCanvasVersion() {
                return canvas.getVersion();
            }

            @Override
            public void submit(JQuickInteraction interaction) {
                JQuickBIEditCommandDispatcher.execute(interaction.getEditCommand(), canvas, context);
            }
        };
    }

    private static Map<String, Object> createdSpec(String id) {
        Map<String, Object> spec = new LinkedHashMap<String, Object>();
        spec.put("id", id);
        spec.put("elementType", JQuickElementType.TEXT.name());
        spec.put("x", 100);
        spec.put("y", 100);
        spec.put("width", 80);
        spec.put("height", 50);
        spec.put("zIndex", 1);
        spec.put("visible", true);
        spec.put("locked", false);
        spec.put("parentId", null);
        spec.put("styleProperties", new LinkedHashMap<String, Object>());
        spec.put("properties", new LinkedHashMap<String, Object>());
        return spec;
    }
}
