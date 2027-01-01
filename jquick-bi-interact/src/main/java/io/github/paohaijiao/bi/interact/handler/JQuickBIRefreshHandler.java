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
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionSecurity;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 刷新交互处理器。目标范围刷新返回局部变量，全量刷新返回整页刷新状态。
 */
@Priority(100)
public final class JQuickBIRefreshHandler extends JQuickBIAbstractHandler {

    /**
     * 创建刷新处理器。
     */
    public JQuickBIRefreshHandler() {
        super("jquick-refresh-handler", JQuickInteractionType.REFRESH);
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        Map<String, Object> params = interaction.getParams();
        String scope = JQuickBIInteractionSecurity.requireNullableText(text(params, "scope"), "scope", 32);
        if (scope == null || scope.isEmpty()) {
            scope = "target";
        }
        scope = scope.toLowerCase(Locale.ROOT);
        if (!"all".equals(scope) && !"target".equals(scope)) {
            throw io.github.paohaijiao.bi.core.exception.JQuickBIException.of(io.github.paohaijiao.bi.core.exception.JQuickErrorCode.INTERACTION_INVALID, "刷新范围只能是 all 或 target");
        }
        Map<String, Object> refresh = new LinkedHashMap<String, Object>();
        refresh.put("scope", scope);
        refresh.put("targetId", interaction.getTargetId());
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("refresh", refresh);
        JQuickInteractionStatus status = "all".equals(scope) ? JQuickInteractionStatus.REFRESH : JQuickInteractionStatus.SUCCESS;
        return result(interaction, status, stateUpdates, java.util.Collections.<io.github.paohaijiao.bi.core.render.JQuickHtmlNode>emptyList(), null);
    }
}
