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

package io.github.paohaijiao.bi.designer.command;

import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.designer.support.JQuickBITestCanvas;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** io/github/paohaijiao/bi/designer/command 包级业务测试。 */
class CommandPackageTest {

    /**
     * 校验命令工厂可从画布快照生成可逆命令。
     */
    @Test
    void factoryCreatesReversibleCommandsFromCanvasSnapshot() {
        JQuickBITestCanvas canvas = new JQuickBITestCanvas("c1");
        Map<String, Object> snapshot = JQuickBIEditCommandFactory.snapshot(canvas);
        assertNotNull(snapshot);
        JQuickEditCommand command = JQuickBIEditCommandFactory.create(
                "c1", "missing", JQuickEditCommandType.MOVE,
                Collections.<String, Object>emptyMap(), snapshot, "operator-1", 0L);
        assertEquals(JQuickEditCommandType.MOVE, command.getCommandType());
        assertEquals(JQuickEditCommandType.MOVE, JQuickBIEditCommandFactory.reverse(command).getCommandType());
    }
}
