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

/**
 * 拖拽状态机状态。状态迁移由设计器实现维护。
 *
 * <p>线程安全：枚举常量不可变。</p>
 */
public enum JQuickDragState {

    IDLE,

    DRAGGING,

    DROPPING,

    COMMITTED,

    REJECTED,

    ROLLED_BACK;

    /**
     * 判断状态是否为终态。
     *
     * @return 终态返回 true
     */
    public boolean isTerminal() {
        return this == COMMITTED || this == REJECTED || this == ROLLED_BACK;
    }
}
