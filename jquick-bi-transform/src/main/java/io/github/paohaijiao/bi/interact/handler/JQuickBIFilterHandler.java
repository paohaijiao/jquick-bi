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
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.interact.link.JQuickBILinkResolution;
import io.github.paohaijiao.bi.interact.link.JQuickBILinkResolver;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionSecurity;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 筛选交互处理器。把筛选值转换为表达式描述并触发目标元素重算。
 */
@Priority(100)
public final class JQuickBIFilterHandler extends JQuickBIAbstractHandler {

    /**
     * 创建筛选处理器。
     */
    public JQuickBIFilterHandler() {
        super("jquick-filter-handler", JQuickInteractionType.FILTER);
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        Map<String, Object> params = interaction.getParams();
        String field = JQuickBIInteractionSecurity.requireText(text(params, "field"), "field", 256);
        String operator = JQuickBIInteractionSecurity.requireNullableText(text(params, "operator"), "operator", 32);
        if (operator == null || operator.isEmpty()) {
            operator = "eq";
        }
        JQuickExpression expression = JQuickBIExpressionSupport.expressionOf(params);
        if (expression == null) {
            expression = JQuickBIExpressionSupport.simple(field, operator);
        }
        JQuickBILinkResolution resolution = JQuickBILinkResolver.resolve(interaction);
        Map<String, Object> filter = new LinkedHashMap<String, Object>();
        filter.put("field", field);
        filter.put("operator", operator);
        filter.put("expression", expression.getSource());
        if (params.containsKey("value")) {
            filter.put("value", params.get("value"));
        }
        if (params.containsKey("values")) {
            filter.put("values", params.get("values"));
        }
        filter.put("targetId", interaction.getTargetId());
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("filter", filter);
        stateUpdates.put("refreshTargets", resolution.getTargets());
        return success(interaction, stateUpdates);
    }
}
