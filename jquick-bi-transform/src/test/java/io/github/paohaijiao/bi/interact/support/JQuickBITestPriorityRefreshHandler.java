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
package io.github.paohaijiao.bi.interact.support;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.spi.interact.JQuickInteractionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用高优先级处理器，验证按优先级仲裁。
 */
@Priority(10)
public final class JQuickBITestPriorityRefreshHandler implements JQuickInteractionHandler {

    @Override
    public String getId() {
        return "jquick-interact-test-priority-refresh";
    }

    @Override
    public boolean supports(JQuickInteractionType type) {
        return type == JQuickInteractionType.REFRESH;
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        JQuickInteractionResult result = new JQuickInteractionResult();
        result.setId(interaction.getId() + ":priority-result");
        result.setStatus(JQuickInteractionStatus.SUCCESS);
        result.setTraceId(interaction.getTraceId());
        Map<String, Object> state = new LinkedHashMap<String, Object>();
        state.put("priorityProbe", Boolean.TRUE);
        result.setStateUpdates(state);
        return result;
    }
}
