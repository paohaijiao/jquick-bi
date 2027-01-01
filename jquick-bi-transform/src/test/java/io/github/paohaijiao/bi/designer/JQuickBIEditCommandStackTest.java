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

package io.github.paohaijiao.bi.designer;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandDocument;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandStack;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditSubmitter;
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

class JQuickBIEditCommandStackTest {

    @Test
    void executeTrimsToMaxDepthAndAppliesCurrentCanvasVersion() {
        List<JQuickInteraction> submitted = new ArrayList<JQuickInteraction>();
        JQuickBIEditCommandStack stack = new JQuickBIEditCommandStack(submitter(submitted), 2);

        for (int i = 1; i <= 3; i++) {
            stack.execute(command("element-" + i));
        }

        assertEquals(2, stack.undoSize());
        assertEquals(0, stack.redoSize());
        assertEquals(3, submitted.size());
        assertEquals(7L, submitted.get(0).getEditCommand().getCanvasVersion());
        assertEquals("element-1", submitted.get(0).getEditCommand().getElementId());
    }

    @Test
    void draftDocumentRestoresUndoAndRedoState() {
        List<JQuickInteraction> submitted = new ArrayList<JQuickInteraction>();
        JQuickBIEditCommandStack stack = new JQuickBIEditCommandStack(submitter(submitted), 5);
        stack.execute(command("element-a"));
        stack.execute(command("element-b"));
        stack.undo();
        assertTrue(stack.canRedo());

        JQuickBIEditCommandDocument document = stack.toDocument();
        assertEquals(5, document.getMaxDepth());
        assertEquals(1, document.getUndo().size());
        assertEquals(1, document.getRedo().size());

        JQuickBIEditCommandStack restored = JQuickBIEditCommandStack.fromDocument(
                document, submitter(new ArrayList<JQuickInteraction>()));
        assertEquals(1, restored.undoSize());
        assertEquals(1, restored.redoSize());
        assertTrue(restored.canUndo());
        assertTrue(restored.canRedo());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIEditCommandStack.fromDocument(null, submitter(submitted)))
                        .getErrorCode());
    }

    @Test
    void emptyStackRejectsUndoRedoAndNullCommands() {
        JQuickBIEditCommandStack stack = new JQuickBIEditCommandStack(
                submitter(new ArrayList<JQuickInteraction>()));
        assertFalse(stack.canUndo());
        assertFalse(stack.canRedo());
        assertEquals(JQuickErrorCode.EDIT_COMMAND_INVALID,
                assertThrows(JQuickBIException.class, stack::undo).getErrorCode());
        assertEquals(JQuickErrorCode.EDIT_COMMAND_INVALID,
                assertThrows(JQuickBIException.class, stack::redo).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> stack.execute(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIEditCommandStack(null, 0)).getErrorCode());
    }

    private static JQuickBIEditSubmitter submitter(final List<JQuickInteraction> submitted) {
        return new JQuickBIEditSubmitter() {
            @Override
            public long currentCanvasVersion() {
                return 7L;
            }

            @Override
            public void submit(JQuickInteraction interaction) {
                submitted.add(interaction);
            }
        };
    }

    private static JQuickEditCommand command(String elementId) {
        Map<String, Object> values = new LinkedHashMap<String, Object>();
        values.put("x", 10);
        return JQuickBIEditCommandFactory.create("c1", elementId, JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), values, "operator-1", 0L);
    }
}
