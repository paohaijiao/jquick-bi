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

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.interact.JQuickDragState;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandStack;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditSubmitter;
import io.github.paohaijiao.bi.designer.coordinate.JQuickBICanvasCoordinate;
import io.github.paohaijiao.bi.designer.coordinate.JQuickBICanvasPoint;
import io.github.paohaijiao.bi.designer.dispatch.JQuickBIEditCommandDispatcher;
import io.github.paohaijiao.bi.designer.placement.JQuickBIDragSession;
import io.github.paohaijiao.bi.designer.state.JQuickBIDragStateMachine;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 命令、坐标、状态机与放置校验测试。
 */
public class JQuickBIDesignerCommandTest {

    @Test
    public void coordinateHandlesScaleAndScroll() {
        for (double scale : new double[]{0.5, 1.0, 2.0}) {
            JQuickBICanvasPoint logical = JQuickBICanvasCoordinate.toCanvas(
                    250, 210, 100, 50, 20, 10, scale);
            JQuickBICanvasPoint screen = JQuickBICanvasCoordinate.toScreen(
                    logical.getX(), logical.getY(), 100, 50, 20, 10, scale);
            assertEquals(250, screen.getX());
            assertEquals(210, screen.getY());
        }
        JQuickBICanvasPoint half = JQuickBICanvasCoordinate.toCanvas(
                250, 210, 100, 50, 20, 10, 0.5);
        assertEquals(340, half.getX());
        assertEquals(340, half.getY());
        assertThrows(JQuickBIException.class,
                () -> JQuickBICanvasCoordinate.toCanvas(1, 1, 0, 0, 0, 0, 0));
    }

    @Test
    public void dragStateMachineCoversCommitAndRejectPaths() {
        JQuickBIDragStateMachine committed = new JQuickBIDragStateMachine();
        final List<JQuickDragState> seen = new ArrayList<JQuickDragState>();
        committed.addListener(transition -> seen.add(transition.getTo()));
        assertEquals(JQuickDragState.IDLE, committed.getState());
        committed.start();
        committed.drop();
        committed.commit();
        assertEquals(JQuickDragState.COMMITTED, committed.getState());
        assertEquals(3, seen.size());
        committed.reset();
        assertEquals(JQuickDragState.IDLE, committed.getState());

        JQuickBIDragStateMachine rejected = new JQuickBIDragStateMachine();
        rejected.start();
        rejected.reject("越界");
        rejected.rollback("越界");
        assertEquals(JQuickDragState.ROLLED_BACK, rejected.getState());
        assertEquals("越界", rejected.getHistory().get(1).getReason());
        assertThrows(JQuickBIException.class, rejected::commit);
    }

    @Test
    public void dragSessionProducesOneUndoRecord() {
        JQuickBITestCanvas canvas = baseCanvas();
        JQuickBIContext context = JQuickBIContext.builder().build();
        JQuickBIEditCommandStack stack = stack(canvas, context);
        JQuickBIDragSession session = new JQuickBIDragSession(
                canvas, context, stack, JQuickLayoutType.GRID);
        session.start("a", null, canvas.getVersion());
        session.previewMove("a", 33, 47);
        assertTrue(session.preview().hasChanges());
        Map<String, Object> after = new LinkedHashMap<String, Object>();
        after.put("x", 30);
        after.put("y", 50);
        JQuickEditCommand command = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), after, "u1", canvas.getVersion());
        session.commit(command);
        assertEquals(1, stack.undoSize());
        assertFalse(session.preview().hasChanges());
        assertEquals(JQuickDragState.COMMITTED, session.stateMachine().getState());
    }

    @Test
    public void sixCommandsUndoRedoKeepCanvasSnapshot() {
        for (JQuickEditCommand command : commands()) {
            JQuickBITestCanvas canvas = baseCanvas();
            JQuickBIContext context = JQuickBIContext.builder().build();
            JQuickBIEditCommandStack stack = stack(canvas, context);
            Map<String, Object> before = JQuickBIEditCommandFactory.snapshot(canvas);
            stack.execute(copy(command));
            Map<String, Object> after = JQuickBIEditCommandFactory.snapshot(canvas);
            assertFalse(before.equals(after), command.getCommandType().name());
            stack.undo();
            assertEquals(before, JQuickBIEditCommandFactory.snapshot(canvas),
                    command.getCommandType().name() + " undo");
            stack.redo();
            assertEquals(after, JQuickBIEditCommandFactory.snapshot(canvas),
                    command.getCommandType().name() + " redo");
        }
    }

    @Test
    public void invalidPlacementRollsBackPreviewState() {
        JQuickBITestCanvas canvas = baseCanvas();
        JQuickBIContext context = JQuickBIContext.builder().build();
        JQuickCanvasElement element = canvas.getElement("a");
        JQuickEditCommand command = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), values("x", 3000, "y", 10),
                "u1", canvas.getVersion());
        assertThrows(JQuickBIException.class,
                () -> JQuickBIEditCommandDispatcher.execute(command, canvas, context));
        assertEquals(10, element.getX());
        assertEquals(20, element.getY());
    }

    @Test
    public void versionConflictAndCircularNestAreRejected() {
        JQuickBITestCanvas canvas = baseCanvas();
        JQuickBIContext context = JQuickBIContext.builder().build();
        JQuickEditCommand stale = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), values("x", 30, "y", 20),
                "u1", canvas.getVersion() + 5);
        assertThrows(JQuickBIException.class,
                () -> JQuickBIEditCommandDispatcher.execute(stale, canvas, context));

        JQuickBITestElement child = (JQuickBITestElement) canvas.getElement("a");
        child.setParentId("container");
        JQuickEditCommand circular = JQuickBIEditCommandFactory.create(
                "c1", "a", JQuickEditCommandType.NEST,
                Collections.<String, Object>emptyMap(), values("parentId", "a"),
                "u1", canvas.getVersion());
        assertThrows(JQuickBIException.class,
                () -> JQuickBIEditCommandDispatcher.execute(circular, canvas, context));
    }

    private static JQuickBITestCanvas baseCanvas() {
        JQuickBITestCanvas canvas = new JQuickBITestCanvas("c1");
        canvas.addElement(element("a", JQuickElementType.TEXT, 10, 20, 100, 60, 1, null));
        canvas.addElement(element("container", JQuickElementType.CONTAINER,
                200, 100, 300, 200, 2, null));
        JQuickBITestElement extra = element("extra", JQuickElementType.TEXT,
                300, 300, 80, 50, 4, null);
        Map<String, Object> properties = new LinkedHashMap<String, Object>();
        properties.put("tag", "text");
        extra.setProperties(properties);
        canvas.addElement(extra);
        return canvas;
    }

    private static JQuickBITestElement element(String id, JQuickElementType type,
                                               int x, int y, int width, int height,
                                               int z, String parentId) {
        JQuickBITestElement element = new JQuickBITestElement(id, type);
        element.setX(x);
        element.setY(y);
        element.setWidth(width);
        element.setHeight(height);
        element.setzIndex(z);
        element.setParentId(parentId);
        return element;
    }

    private static JQuickBIEditCommandStack stack(JQuickBITestCanvas canvas,
                                                   JQuickBIContext context) {
        JQuickBIEditSubmitter submitter = new JQuickBIEditSubmitter() {
            @Override
            public long currentCanvasVersion() {
                return canvas.getVersion();
            }

            @Override
            public void submit(JQuickInteraction interaction) {
                JQuickBIEditCommandDispatcher.execute(
                        interaction.getEditCommand(), canvas, context);
            }
        };
        return new JQuickBIEditCommandStack(submitter, 10);
    }

    private static List<JQuickEditCommand> commands() {
        List<JQuickEditCommand> result = new ArrayList<JQuickEditCommand>();
        result.add(JQuickBIEditCommandFactory.create("c1", "new", JQuickEditCommandType.CREATE,
                Collections.<String, Object>emptyMap(), createdSpec("new"),
                "u1", 0));
        result.add(JQuickBIEditCommandFactory.create("c1", "a", JQuickEditCommandType.MOVE,
                values("x", 10, "y", 20), values("x", 120, "y", 130), "u1", 0));
        result.add(JQuickBIEditCommandFactory.create("c1", "a", JQuickEditCommandType.RESIZE,
                values("width", 100, "height", 60), values("width", 150, "height", 90), "u1", 0));
        result.add(JQuickBIEditCommandFactory.create("c1", "a", JQuickEditCommandType.NEST,
                values("parentId", null, "x", 10, "y", 20),
                values("parentId", "container", "x", 20, "y", 20), "u1", 0));
        result.add(JQuickBIEditCommandFactory.create("c1", "a", JQuickEditCommandType.REORDER,
                values("zIndex", 1), values("zIndex", 9), "u1", 0));
        Map<String, Object> extra = createdSpec("extra");
        Map<String, Object> beforeDelete = new LinkedHashMap<String, Object>();
        beforeDelete.put(JQuickBIEditCommandFactory.ELEMENT_SPEC, extra);
        result.add(JQuickBIEditCommandFactory.create("c1", "extra", JQuickEditCommandType.DELETE,
                beforeDelete, Collections.<String, Object>emptyMap(), "u1", 0));
        return result;
    }

    private static Map<String, Object> createdSpec(String id) {
        Map<String, Object> spec = new LinkedHashMap<String, Object>();
        spec.put("id", id);
        spec.put("elementType", JQuickElementType.TEXT.name());
        spec.put("x", "new".equals(id) ? 100 : 300);
        spec.put("y", "new".equals(id) ? 100 : 300);
        spec.put("width", 80);
        spec.put("height", 50);
        spec.put("zIndex", 4);
        spec.put("visible", true);
        spec.put("locked", false);
        spec.put("parentId", null);
        spec.put("styleProperties", new LinkedHashMap<String, Object>());
        Map<String, Object> properties = new LinkedHashMap<String, Object>();
        properties.put("tag", "text");
        spec.put("properties", properties);
        return spec;
    }

    private static JQuickEditCommand copy(JQuickEditCommand source) {
        return JQuickBIEditCommandFactory.create(source.getCanvasId(), source.getElementId(),
                source.getCommandType(), source.getBeforeValue(), source.getAfterValue(),
                source.getOperator(), source.getCanvasVersion());
    }

    private static Map<String, Object> values(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }
}
