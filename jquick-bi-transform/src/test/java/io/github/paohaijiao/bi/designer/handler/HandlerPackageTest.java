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

package io.github.paohaijiao.bi.designer.handler;

import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/designer/handler 包级业务测试：编辑命令处理器类型分派。 */
class HandlerPackageTest {

    /**
     * 校验编辑命令处理器声明标识且只支持各自唯一命令类型。
     */
    @Test
    void handlersDeclareIdsAndSupportOnlyTheirCommandType() {
        JQuickBIEditHandlerSupport[] handlers = {
                new JQuickBICreateHandler(),
                new JQuickBIDeleteHandler(),
                new JQuickBIMoveHandler(),
                new JQuickBINestHandler(),
                new JQuickBIReorderHandler(),
                new JQuickBIResizeHandler()
        };
        JQuickEditCommandType[] types = JQuickEditCommandType.values();
        for (JQuickBIEditHandlerSupport handler : handlers) {
            assertTrue(handler.getId().startsWith("jquick-designer-"));
            int supported = 0;
            for (JQuickEditCommandType type : types) {
                if (handler.supports(type)) {
                    supported++;
                }
            }
            assertEquals(1, supported);
            assertFalse(handler.supports(null));
        }
    }

    /**
     * 校验每个编辑命令处理器只匹配其专属命令类型。
     */
    @Test
    void eachHandlerMatchesItsSpecificCommandType() {
        assertTrue(new JQuickBICreateHandler().supports(JQuickEditCommandType.CREATE));
        assertFalse(new JQuickBICreateHandler().supports(JQuickEditCommandType.DELETE));
        assertTrue(new JQuickBIDeleteHandler().supports(JQuickEditCommandType.DELETE));
        assertTrue(new JQuickBIMoveHandler().supports(JQuickEditCommandType.MOVE));
        assertTrue(new JQuickBINestHandler().supports(JQuickEditCommandType.NEST));
        assertTrue(new JQuickBIReorderHandler().supports(JQuickEditCommandType.REORDER));
        assertTrue(new JQuickBIResizeHandler().supports(JQuickEditCommandType.RESIZE));
    }
}
