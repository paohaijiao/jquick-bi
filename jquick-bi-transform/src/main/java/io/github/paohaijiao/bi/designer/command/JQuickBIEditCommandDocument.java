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

import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
/**
 * 命令栈持久化表示。undo 与 redo 均以最近操作在前。
 *
 * <p>线程安全：实例为普通数据对象，由调用方约束并发。</p>
 */
@Data
public final class JQuickBIEditCommandDocument {

    private int maxDepth;

    private List<JQuickEditCommand> undo = new ArrayList<JQuickEditCommand>();

    private List<JQuickEditCommand> redo = new ArrayList<JQuickEditCommand>();

    /**
     * 设置撤销栈。
     *
     * @param undo 撤销栈
     */
    public void setUndo(List<JQuickEditCommand> undo) {
        this.undo = undo == null ? new ArrayList<JQuickEditCommand>() : new ArrayList<JQuickEditCommand>(undo);
    }

    /**
     * 设置重做栈。
     *
     * @param redo 重做栈
     */
    public void setRedo(List<JQuickEditCommand> redo) {
        this.redo = redo == null ? new ArrayList<JQuickEditCommand>() : new ArrayList<JQuickEditCommand>(redo);
    }
}
