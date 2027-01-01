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

package io.github.paohaijiao.bi.designer.state;

import io.github.paohaijiao.bi.core.interact.JQuickDragState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** io/github/paohaijiao/bi/designer/state 包级业务测试。 */
class StatePackageTest {

    /**
     * 校验状态机记录状态迁移。
     */
    @Test
    void stateMachineRecordsTransitions() {
        JQuickBIDragStateMachine machine = new JQuickBIDragStateMachine();
        machine.start();
        machine.reject("越界");
        JQuickBIDragTransition transition = machine.getHistory().get(1);
        assertEquals(JQuickDragState.DRAGGING, transition.getFrom());
        assertEquals(JQuickDragState.REJECTED, transition.getTo());
        assertEquals("越界", transition.getReason());
    }
}
