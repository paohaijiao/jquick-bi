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
package io.github.paohaijiao.bi.designer.state;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickDragState;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 拖拽状态机。状态迁移可观测，非法迁移被拒绝。
 *
 * <p>线程安全：实例由单次拖拽持有，不保证并发迁移安全。</p>
 */
@Data
public final class JQuickBIDragStateMachine {

    private final List<JQuickBIDragStateListener> listeners = new ArrayList<JQuickBIDragStateListener>();

    private final List<JQuickBIDragTransition> history = new ArrayList<JQuickBIDragTransition>();

    private JQuickDragState state = JQuickDragState.IDLE;

    /**
     * 添加状态迁移监听器
     */
    public void addListener(JQuickBIDragStateListener listener) {
        if (listener == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "状态监听器不能为 null");
        }
        listeners.add(listener);
    }

    /**
     * 返回迁移历史的不可修改视图
     */
    public List<JQuickBIDragTransition> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * 开始拖拽。
     *
     * @throws JQuickBIException 当前状态不是 IDLE
     */
    public void start() {
        move(JQuickDragState.DRAGGING, JQuickDragState.IDLE, null);
    }

    /**
     * 进入放置阶段。
     *
     * @throws JQuickBIException 当前状态不是 DRAGGING
     */
    public void drop() {
        move(JQuickDragState.DROPPING, JQuickDragState.DRAGGING, null);
    }

    /**
     * 提交成功。
     *
     * @throws JQuickBIException 当前状态不是 DROPPING
     */
    public void commit() {
        move(JQuickDragState.COMMITTED, JQuickDragState.DROPPING, null);
    }

    /**
     * 拒绝放置
     */
    public void reject(String reason) {
        if (state.isTerminal()) {
            throw illegal(JQuickDragState.REJECTED);
        }
        transition(JQuickDragState.REJECTED, reason);
    }

    /**
     * 回退预览
     */
    public void rollback(String reason) {
        if (state != JQuickDragState.REJECTED && state != JQuickDragState.DROPPING) {
            throw illegal(JQuickDragState.ROLLED_BACK);
        }
        transition(JQuickDragState.ROLLED_BACK, reason);
    }

    /**
     * 重置为空闲状态
     */
    public void reset() {
        if (!state.isTerminal()) {
            throw illegal(JQuickDragState.IDLE);
        }
        transition(JQuickDragState.IDLE, null);
    }

    private void move(JQuickDragState target, JQuickDragState required, String reason) {
        if (state != required) {
            throw illegal(target);
        }
        transition(target, reason);
    }

    private void transition(JQuickDragState target, String reason) {
        JQuickDragState previous = state;
        state = target;
        JQuickBIDragTransition record = new JQuickBIDragTransition(previous, target, reason, System.currentTimeMillis());
        history.add(record);
        for (JQuickBIDragStateListener listener : listeners) {
            listener.onTransition(record);
        }
    }

    private JQuickBIException illegal(JQuickDragState target) {
        return JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "拖拽状态不能从 " + state.name() + " 迁移到 " + target.name());
    }
}
