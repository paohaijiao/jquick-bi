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
import io.github.paohaijiao.bi.interact.dispatch.JQuickBIInteractionResults;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用编辑处理器，模拟编辑态模块注册的处理器。
 */
@Priority(50)
public final class JQuickBITestEditHandler implements JQuickInteractionHandler {

    @Override
    public String getId() {
        return "jquick-interact-test-edit-handler";
    }

    @Override
    public boolean supports(JQuickInteractionType type) {
        return type == JQuickInteractionType.EDIT;
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        Map<String, Object> state = new LinkedHashMap<String, Object>();
        state.put("handler", getId());
        state.put("commandType", interaction.getEditCommand().getCommandType().name());
        return JQuickBIInteractionResults.create(interaction, JQuickInteractionStatus.SUCCESS,
                state, null, null);
    }
}
