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
package io.github.paohaijiao.bi.designer.command;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * 编辑命令栈。一次拖拽只记录一条命令；撤销与重做均生成新命令提交服务端
 */
public final class JQuickBIEditCommandStack {

    private final Deque<JQuickEditCommand> undoStack = new ArrayDeque<JQuickEditCommand>();

    private final Deque<JQuickEditCommand> redoStack = new ArrayDeque<JQuickEditCommand>();

    private final JQuickBIEditSubmitter submitter;

    private final int maxDepth;

    /**
     * 创建命令栈，栈深 100
     */
    public JQuickBIEditCommandStack(JQuickBIEditSubmitter submitter) {
        this(submitter, 100);
    }

    /**
     * 创建命令栈
     */
    public JQuickBIEditCommandStack(JQuickBIEditSubmitter submitter, int maxDepth) {
        if (submitter == null || maxDepth < 1) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "提交入口与栈深必须有效");
        }
        this.submitter = submitter;
        this.maxDepth = maxDepth;
    }

    /**
     * 执行并提交命令
     */
    public JQuickEditCommand execute(JQuickEditCommand command) {
        if (command == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令不能为 null");
        }
        submit(command);
        undoStack.addFirst(copy(command));
        trim(undoStack);
        redoStack.clear();
        return command;
    }

    /**
     * 撤销最近命令
     */
    public JQuickEditCommand undo() {
        if (undoStack.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "没有可撤销的编辑操作");
        }
        JQuickEditCommand reverse = submitReverse(undoStack.peekFirst());
        undoStack.removeFirst();
        redoStack.addFirst(copy(reverse));
        trim(redoStack);
        return reverse;
    }

    /**
     * 重做最近撤销的命令
     */
    public JQuickEditCommand redo() {
        if (redoStack.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "没有可重做的编辑操作");
        }
        JQuickEditCommand forward = submitReverse(redoStack.peekFirst());
        redoStack.removeFirst();
        undoStack.addFirst(copy(forward));
        trim(undoStack);
        return forward;
    }

    /**
     * 判断是否可以撤销
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * 判断是否可以重做
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * 返回撤销栈深度
     */
    public int undoSize() {
        return undoStack.size();
    }

    /**
     * 返回重做栈深度
     */
    public int redoSize() {
        return redoStack.size();
    }

    /**
     * 导出草稿
     */
    public JQuickBIEditCommandDocument toDocument() {
        JQuickBIEditCommandDocument document = new JQuickBIEditCommandDocument();
        document.setMaxDepth(maxDepth);
        document.setUndo(new ArrayList<JQuickEditCommand>(undoStack));
        document.setRedo(new ArrayList<JQuickEditCommand>(redoStack));
        return document;
    }

    /**
     * 从草稿恢复命令栈
     */
    public static JQuickBIEditCommandStack fromDocument(JQuickBIEditCommandDocument document, JQuickBIEditSubmitter submitter) {
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "命令栈文档不能为 null");
        }
        int depth = document.getMaxDepth() > 0 ? document.getMaxDepth() : 100;
        JQuickBIEditCommandStack stack = new JQuickBIEditCommandStack(submitter, depth);
        for (JQuickEditCommand command : document.getUndo()) {
            stack.undoStack.addLast(copy(command));
        }
        for (JQuickEditCommand command : document.getRedo()) {
            stack.redoStack.addLast(copy(command));
        }
        return stack;
    }

    private JQuickEditCommand submitReverse(JQuickEditCommand source) {
        JQuickEditCommand reverse = JQuickBIEditCommandFactory.reverse(source);
        submit(reverse);
        return reverse;
    }

    private void submit(JQuickEditCommand command) {
        long currentVersion = submitter.currentCanvasVersion();
        if (currentVersion > 0) {
            command.setCanvasVersion(currentVersion);
        }
        JQuickInteraction interaction = JQuickBIEditCommandFactory.toInteraction(command, null);
        submitter.submit(interaction);
    }

    private void trim(Deque<JQuickEditCommand> target) {
        while (target.size() > maxDepth) {
            target.removeLast();
        }
    }

    private static JQuickEditCommand copy(JQuickEditCommand source) {
        if (source == null) {
            return null;
        }
        JQuickEditCommand result = JQuickBIEditCommandFactory.create(
                source.getCanvasId(), source.getElementId(), source.getCommandType(),
                source.getBeforeValue(), source.getAfterValue(), source.getOperator(),
                source.getCanvasVersion());
        result.setId(source.getId());
        result.setParentId(source.getParentId());
        result.setIndex(source.getIndex());
        result.setTimestamp(source.getTimestamp());
        return result;
    }
}
