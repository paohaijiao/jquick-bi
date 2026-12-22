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
package io.github.paohaijiao.bi.core.interact;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.interact.JQuickInteractionHandler;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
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
 * 交互协议与编辑命令测试。
 */
class JQuickInteractionContractTest {

    private final JQuickBIContext context = JQuickBIContext.builder().tenantId("tenant-a").traceId("trace-1").build();

    @Test
    void interactionCarriesEditCommandAsPayload() {
        JQuickEditCommand command = editCommand();
        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setType(JQuickInteractionType.EDIT);
        interaction.setTargetId("element-1");
        interaction.setSourceCanvasId("canvas-1");
        interaction.setCanvasVersion(7L);
        interaction.setTraceId("trace-1");
        interaction.setParams(Collections.<String, Object>singletonMap("source", "designer"));
        interaction.setEditCommand(command);
        interaction.setBiContext(context);

        assertEquals(JQuickInteractionType.EDIT, interaction.getType());
        assertEquals(command, interaction.getEditCommand());
        assertEquals("trace-1", interaction.getBiContext().getTraceId());
        assertEquals(7L, interaction.getCanvasVersion());
    }

    @Test
    void editCommandSurvivesJsonRoundTrip() {
        JQuickEditCommand source = editCommand();
        String json = JQuickJsonUtils.toJson(source);
        JQuickEditCommand restored = JQuickJsonUtils.fromJson(json, JQuickEditCommand.class);

        assertNotNull(restored);
        assertEquals(JQuickEditCommandType.MOVE, restored.getCommandType());
        assertEquals("canvas-1", restored.getCanvasId());
        assertEquals("element-1", restored.getElementId());
        assertEquals(7L, restored.getCanvasVersion());
        assertEquals(20, ((Number) restored.getAfterValue().get("x")).intValue());
        assertEquals("designer", restored.getOperator());
    }

    @Test
    void dispatchSelectsHandlerSupportingInteractionType() {
        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setType(JQuickInteractionType.FILTER);
        interaction.setTargetId("filter-1");
        List<JQuickInteractionHandler> handlers = Arrays.asList(
                new EditHandler(), new FilterHandler());

        JQuickInteractionHandler selected = handlers.stream()
                .filter(handler -> handler.supports(interaction.getType()))
                .findFirst()
                .orElseThrow(AssertionError::new);
        JQuickInteractionResult result = selected.handle(interaction, context);

        assertEquals(JQuickInteractionStatus.SUCCESS, result.getStatus());
        assertEquals("trace-1", result.getTraceId());
    }

    @Test
    void editHandlerProducesRedirectResultForEditInteraction() {
        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setType(JQuickInteractionType.EDIT);
        interaction.setTargetId("element-1");
        interaction.setEditCommand(editCommand());

        JQuickInteractionResult result = new EditHandler().handle(interaction, context);
        assertEquals(JQuickInteractionStatus.REFRESH, result.getStatus());
        assertEquals("canvas-1", result.getStateUpdates().get("canvasId"));
    }

    @Test
    void interactionResultCarriesAstNodes() {
        JQuickHtmlNode node = new JQuickHtmlNode() {
            @Override
            public String getNodeName() {
                return "span";
            }

            @Override
            public void render(StringBuilder out) {
                out.append("<span>局部</span>");
            }

            @Override
            public String toString() {
                StringBuilder out = new StringBuilder();
                render(out);
                return out.toString();
            }
        };
        JQuickInteractionResult result = new JQuickInteractionResult();
        result.setStatus(JQuickInteractionStatus.SUCCESS);
        result.setNodes(Collections.singletonList(node));
        assertEquals("<span>局部</span>", result.getNodes().get(0).toString());
        assertThrows(UnsupportedOperationException.class, () -> result.getNodes().clear());
    }

    @Test
    void dragStateMarksTerminalStates() {
        assertFalse(JQuickDragState.IDLE.isTerminal());
        assertFalse(JQuickDragState.DROPPING.isTerminal());
        assertTrue(JQuickDragState.COMMITTED.isTerminal());
        assertTrue(JQuickDragState.REJECTED.isTerminal());
        assertTrue(JQuickDragState.ROLLED_BACK.isTerminal());
    }

    @Test
    void incompleteInteractionIsRejected() {
        JQuickInteraction interaction = new JQuickInteraction();
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> interaction.setType(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> interaction.setTargetId("")).getErrorCode());
    }

    private static JQuickEditCommand editCommand() {
        JQuickEditCommand command = new JQuickEditCommand();
        command.setId("command-1");
        command.setCommandType(JQuickEditCommandType.MOVE);
        command.setCanvasId("canvas-1");
        command.setElementId("element-1");
        command.setCanvasVersion(7L);
        command.setOperator("designer");
        command.setTimestamp(1765000000000L);
        command.setBeforeValue(Collections.<String, Object>singletonMap("x", 10));
        Map<String, Object> after = new LinkedHashMap<String, Object>();
        after.put("x", 20);
        after.put("y", 30);
        command.setAfterValue(after);
        return command;
    }

    private static class FilterHandler implements JQuickInteractionHandler {

        @Override
        public String getId() {
            return "filter";
        }

        @Override
        public boolean supports(JQuickInteractionType type) {
            return type == JQuickInteractionType.FILTER;
        }

        @Override
        public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
            JQuickInteractionResult result = new JQuickInteractionResult();
            result.setStatus(JQuickInteractionStatus.SUCCESS);
            result.setTraceId(context.getTraceId());
            return result;
        }
    }

    private static class EditHandler implements JQuickInteractionHandler {

        @Override
        public String getId() {
            return "edit";
        }

        @Override
        public boolean supports(JQuickInteractionType type) {
            return type == JQuickInteractionType.EDIT;
        }

        @Override
        public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
            JQuickInteractionResult result = new JQuickInteractionResult();
            result.setStatus(JQuickInteractionStatus.REFRESH);
            result.setStateUpdates(Collections.<String, Object>singletonMap(
                    "canvasId", interaction.getEditCommand().getCanvasId()));
            return result;
        }
    }
}
