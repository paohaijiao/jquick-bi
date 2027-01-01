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
package io.github.paohaijiao.bi.interact;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.interact.client.JQuickBIClientResource;
import io.github.paohaijiao.bi.interact.client.JQuickBIClientResources;
import io.github.paohaijiao.bi.interact.dispatch.JQuickBIInteractionDispatcher;
import io.github.paohaijiao.bi.interact.handler.JQuickBIDrillHandler;
import io.github.paohaijiao.bi.interact.handler.JQuickBIRefreshHandler;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionCodec;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionFactory;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionValidator;
import io.github.paohaijiao.bi.interact.support.JQuickBITestHierarchy;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 交互协议、分发、幂等、隔离与客户端资源测试。
 */
public class JQuickBIInteractionTest {

    @Test
    public void protocolRoundTripKeepsFieldsAndDropsCredential() {
        JQuickBIContext context = context();
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("field", "amount");
        params.put("enabled", Boolean.FALSE);
        JQuickInteraction source = JQuickBIInteractionFactory.fromEvent(
                "filter", "chart-1", context, params);
        source.setSourceCanvasId("canvas-1");
        source.setCanvasVersion(7L);

        String json = JQuickBIInteractionCodec.serialize(source);
        assertFalse(json.contains("secret-token"), "序列化结果不应携带凭证");
        JQuickInteraction restored = JQuickBIInteractionCodec.deserialize(json, context);

        assertEquals(JQuickInteractionType.FILTER, restored.getType());
        assertEquals("chart-1", restored.getTargetId());
        assertEquals("canvas-1", restored.getSourceCanvasId());
        assertEquals(7L, restored.getCanvasVersion());
        assertEquals(source.getTraceId(), restored.getTraceId());
        assertEquals("amount", restored.getParams().get("field"));
        assertEquals(Boolean.FALSE, restored.getParams().get("enabled"));
        assertSame(context, restored.getBiContext());

        Map<String, Object> audit = JQuickBIInteractionCodec.toAuditMap(source);
        assertFalse(audit.toString().contains("secret-token"));
        assertEquals("tenant-1", ((Map<?, ?>) audit.get("contextRef")).get("tenantId"));
    }

    @Test
    public void allInteractionTypesProduceResults() {
        JQuickBIInteractionDispatcher dispatcher = new JQuickBIInteractionDispatcher();
        JQuickBIContext context = context();

        JQuickInteractionResult filter = dispatcher.dispatch(
                JQuickBIInteractionFactory.create(JQuickInteractionType.FILTER, "chart-1", context,
                        params("field", "amount", "value", 12)), context);
        assertEquals(JQuickInteractionStatus.SUCCESS, filter.getStatus());
        assertEquals("eq", filterMap(filter).get("operator"));

        JQuickInteractionResult drill = dispatcher.dispatch(
                JQuickBIInteractionFactory.create(JQuickInteractionType.DRILL, "chart-1", context,
                        params("hierarchy", new JQuickBITestHierarchy("province", "city"),
                                "level", 1, "value", "杭州")), context);
        assertEquals(JQuickInteractionStatus.SUCCESS, drill.getStatus());
        assertEquals("city", drillMap(drill).get("dimension"));
        assertFalse(drill.getNodes().isEmpty());

        JQuickInteractionResult link = dispatcher.dispatch(
                JQuickBIInteractionFactory.create(JQuickInteractionType.LINK, "chart-1", context,
                        params("sourceId", "a", "links", links())), context);
        assertEquals(Arrays.asList("b", "c"), link.getStateUpdates().get("refreshTargets"));

        JQuickInteractionResult sort = dispatcher.dispatch(
                JQuickBIInteractionFactory.create(JQuickInteractionType.SORT, "table-1", context,
                        params("field", "amount", "direction", "DESC")), context);
        assertEquals("desc", sortMap(sort).get("direction"));

        JQuickInteractionResult page = dispatcher.dispatch(
                JQuickBIInteractionFactory.create(JQuickInteractionType.PAGE, "table-1", context,
                        params("pageNo", 99, "pageSize", 10, "total", 25)), context);
        assertEquals(3, pageMap(page).get("pageNo"));
        assertEquals(Boolean.TRUE, pageMap(page).get("adjusted"));

        JQuickInteractionResult refresh = dispatcher.dispatch(
                JQuickBIInteractionFactory.create(JQuickInteractionType.REFRESH, "chart-1", context,
                        params("scope", "target")), context);
        assertEquals(Boolean.TRUE, refresh.getStateUpdates().get("priorityProbe"));

        JQuickEditCommand command = new JQuickEditCommand();
        command.setId("cmd-1");
        command.setCommandType(JQuickEditCommandType.MOVE);
        command.setCanvasId("canvas-1");
        command.setElementId("chart-1");
        command.setCanvasVersion(7L);
        JQuickInteractionResult edit = dispatcher.dispatch(
                JQuickBIInteractionFactory.edit("chart-1", command, context), context);
        assertEquals("jquick-interact-test-edit-handler", edit.getStateUpdates().get("handler"));
        assertEquals("MOVE", edit.getStateUpdates().get("commandType"));
    }

    @Test
    public void linkCycleIsRejectedBeforeHandler() {
        JQuickBIInteractionDispatcher dispatcher = new JQuickBIInteractionDispatcher();
        Map<String, Object> links = new LinkedHashMap<String, Object>();
        links.put("a", Arrays.asList("b"));
        links.put("b", Arrays.asList("a"));
        JQuickInteraction interaction = JQuickBIInteractionFactory.create(
                JQuickInteractionType.LINK, "chart-1", context(),
                params("sourceId", "a", "links", links));
        JQuickInteractionResult result = dispatcher.dispatch(interaction, context());
        assertEquals(JQuickInteractionStatus.REJECTED, result.getStatus());
        assertTrue(result.getMessage().contains("成环"));
    }

    @Test
    public void idempotencyReturnsSameResultAndRejectsTraceReuse() {
        JQuickBIInteractionDispatcher dispatcher = new JQuickBIInteractionDispatcher();
        JQuickBIContext context = context();
        JQuickInteraction first = JQuickBIInteractionFactory.create("trace-idempotent",
                JQuickInteractionType.SORT, "table-1", context,
                params("field", "amount", "direction", "asc"));
        JQuickInteractionResult original = dispatcher.dispatch(first, context);
        JQuickInteractionResult repeated = dispatcher.dispatch(first, context);
        assertSame(original, repeated);

        JQuickInteraction changed = JQuickBIInteractionFactory.create("trace-idempotent",
                JQuickInteractionType.SORT, "table-1", context,
                params("field", "profit", "direction", "asc"));
        assertThrows(JQuickBIException.class, () -> dispatcher.dispatch(changed, context));
    }

    @Test
    public void drillFragmentEscapesDynamicText() {
        JQuickBIInteractionDispatcher dispatcher = new JQuickBIInteractionDispatcher();
        JQuickInteraction interaction = JQuickBIInteractionFactory.create(
                JQuickInteractionType.DRILL, "chart-1", context(),
                params("dimension", "city", "value", "<b>华东</b>"));
        JQuickInteractionResult result = dispatcher.dispatch(interaction, context());
        String html = result.getNodes().get(0).toString();
        assertTrue(html.contains("&lt;b&gt;华东&lt;/b&gt;"));
        assertFalse(html.contains("<b>华东</b>"));
    }

    @Test
    public void validatorRejectsUnsafeTextAndVersionMismatch() {
        JQuickBIContext context = context();
        JQuickInteraction unsafe = JQuickBIInteractionFactory.create(
                JQuickInteractionType.FILTER, "chart-1", context,
                params("field", "amount", "value", "<script>alert(1)</script>"));
        assertThrows(JQuickBIException.class,
                () -> JQuickBIInteractionValidator.validate(unsafe, context));

        JQuickEditCommand command = new JQuickEditCommand();
        command.setId("cmd-2");
        command.setCommandType(JQuickEditCommandType.MOVE);
        command.setCanvasId("canvas-1");
        command.setElementId("chart-1");
        command.setCanvasVersion(9L);
        JQuickInteraction edit = JQuickBIInteractionFactory.edit("chart-1", command, context);
        edit.setCanvasVersion(7L);
        assertThrows(JQuickBIException.class,
                () -> JQuickBIInteractionValidator.validate(edit, context));
    }

    @Test
    public void builtInRefreshAndDrillHandlersAreDiscoverable() {
        JQuickBIRefreshHandler refresh = new JQuickBIRefreshHandler();
        JQuickBIDrillHandler drill = new JQuickBIDrillHandler();
        assertTrue(refresh.supports(JQuickInteractionType.REFRESH));
        assertTrue(drill.supports(JQuickInteractionType.DRILL));
        assertFalse(refresh.supports(JQuickInteractionType.FILTER));
    }

    @Test
    public void clientScriptEscapesContentAndProvidesFallback() {
        String script = JQuickBIClientResources.script();
        assertTrue(script.contains("function escapeHtml"));
        assertTrue(script.contains("function sanitizeHtml"));
        assertTrue(script.contains("function buildFallbackUrl"));
        assertTrue(script.contains("X-JQuick-CSRF"));
        assertFalse(script.contains("eval("));
        List<JQuickBIClientResource> resources = JQuickBIClientResources.manifest();
        assertEquals(1, resources.size());
        assertEquals("form-get", resources.get(0).getFallback());
        assertEquals("application/javascript; charset=UTF-8", resources.get(0).getContentType());
        assertNotNull(resources.get(0).getContent());
    }

    private JQuickBIContext context() {
        return JQuickBIContext.builder()
                .tenantId("tenant-1")
                .userId("user-1")
                .credential("secret-token")
                .build();
    }

    private Map<String, Object> params(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }

    private Map<String, Object> links() {
        Map<String, Object> links = new LinkedHashMap<String, Object>();
        links.put("a", Arrays.asList("b", "c"));
        links.put("b", Arrays.asList("c"));
        return links;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> filterMap(JQuickInteractionResult result) {
        return (Map<String, Object>) result.getStateUpdates().get("filter");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> drillMap(JQuickInteractionResult result) {
        return (Map<String, Object>) result.getStateUpdates().get("drill");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sortMap(JQuickInteractionResult result) {
        return (Map<String, Object>) result.getStateUpdates().get("sort");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> pageMap(JQuickInteractionResult result) {
        return (Map<String, Object>) result.getStateUpdates().get("page");
    }
}
