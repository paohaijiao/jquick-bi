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
import io.github.paohaijiao.bi.interact.link.JQuickBILinkResolution;
import io.github.paohaijiao.bi.interact.link.JQuickBILinkResolver;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 联动交互处理器。发起前完成环检测，输出直接与传递目标。
 */
@Priority(100)
public final class JQuickBILinkHandler extends JQuickBIAbstractHandler {

    /**
     * 创建联动处理器。
     */
    public JQuickBILinkHandler() {
        super("jquick-link-handler", JQuickInteractionType.LINK);
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        JQuickBILinkResolution resolution = JQuickBILinkResolver.resolve(interaction);
        Map<String, Object> link = new LinkedHashMap<String, Object>();
        link.put("source", resolution.getSource());
        link.put("targets", resolution.getTargets());
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("link", link);
        stateUpdates.put("refreshTargets", resolution.getTargets());
        return success(interaction, stateUpdates);
    }
}
