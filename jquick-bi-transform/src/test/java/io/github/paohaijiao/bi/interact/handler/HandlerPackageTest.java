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

package io.github.paohaijiao.bi.interact.handler;

import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/interact/handler 包级业务测试：交互处理器类型分派。 */
class HandlerPackageTest {

    /**
     * 校验交互处理器声明标识且只支持各自唯一交互类型。
     */
    @Test
    void handlersDeclareIdsAndSupportOnlyTheirInteractionType() {
        JQuickBIAbstractHandler[] handlers = {
                new JQuickBIDrillHandler(),
                new JQuickBIFilterHandler(),
                new JQuickBILinkHandler(),
                new JQuickBIPageHandler(),
                new JQuickBIRefreshHandler(),
                new JQuickBISortHandler()
        };
        JQuickInteractionType[] types = JQuickInteractionType.values();
        for (JQuickBIAbstractHandler handler : handlers) {
            assertTrue(handler.getId().startsWith("jquick-"));
            int supported = 0;
            for (JQuickInteractionType type : types) {
                if (handler.supports(type)) {
                    supported++;
                }
            }
            assertEquals(1, supported);
            assertFalse(handler.supports(null));
        }
    }

    /**
     * 校验每个交互处理器只匹配其专属交互类型。
     */
    @Test
    void eachHandlerMatchesItsSpecificInteractionType() {
        assertTrue(new JQuickBIDrillHandler().supports(JQuickInteractionType.DRILL));
        assertFalse(new JQuickBIDrillHandler().supports(JQuickInteractionType.FILTER));
        assertTrue(new JQuickBIFilterHandler().supports(JQuickInteractionType.FILTER));
        assertTrue(new JQuickBILinkHandler().supports(JQuickInteractionType.LINK));
        assertTrue(new JQuickBIPageHandler().supports(JQuickInteractionType.PAGE));
        assertTrue(new JQuickBIRefreshHandler().supports(JQuickInteractionType.REFRESH));
        assertTrue(new JQuickBISortHandler().supports(JQuickInteractionType.SORT));
    }
}
