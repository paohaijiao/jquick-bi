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
package io.github.paohaijiao.bi.interact.handler;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.interact.link.JQuickBIDrillResolution;
import io.github.paohaijiao.bi.interact.link.JQuickBIDrillResolver;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionSecurity;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 下钻交互处理器。返回局部节点，保持画布其余部分不变。
 */
@Priority(100)
public final class JQuickBIDrillHandler extends JQuickBIAbstractHandler {

    /**
     * 创建下钻处理器。
     */
    public JQuickBIDrillHandler() {
        super("jquick-drill-handler", JQuickInteractionType.DRILL);
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        JQuickBIDrillResolution resolution = JQuickBIDrillResolver.resolve(interaction, context);
        String value = JQuickBIInteractionSecurity.requireNullableText(resolution.getValue(), "value", 4096);
        Map<String, Object> drill = new LinkedHashMap<String, Object>();
        drill.put("hierarchy", resolution.getHierarchy());
        drill.put("dimension", resolution.getDimension());
        drill.put("level", resolution.getLevel());
        drill.put("value", value);
        drill.put("targetId", interaction.getTargetId());
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("drill", drill);
        return partial(interaction, stateUpdates, JQuickBIFragmentSupport.drillFragment(interaction.getTargetId(), resolution.getDimension(), value));
    }
}
