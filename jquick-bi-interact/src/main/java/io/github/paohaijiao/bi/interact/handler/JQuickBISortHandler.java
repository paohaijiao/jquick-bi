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
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionSecurity;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 排序交互处理器。校验字段名与排序方向后输出排序状态。
 */
@Priority(100)
public final class JQuickBISortHandler extends JQuickBIAbstractHandler {

    /**
     * 创建排序处理器。
     */
    public JQuickBISortHandler() {
        super("jquick-sort-handler", JQuickInteractionType.SORT);
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        Map<String, Object> params = interaction.getParams();
        String field = JQuickBIInteractionSecurity.requireText(text(params, "field"), "field", 256);
        String direction = JQuickBIInteractionSecurity.requireNullableText(text(params, "direction"), "direction", 16);
        if (direction == null || direction.isEmpty()) {
            direction = "asc";
        }
        direction = direction.toLowerCase(Locale.ROOT);
        if (!"asc".equals(direction) && !"desc".equals(direction)) {
            throw io.github.paohaijiao.bi.core.exception.JQuickBIException.of(io.github.paohaijiao.bi.core.exception.JQuickErrorCode.INTERACTION_INVALID, "排序方向只能是 asc 或 desc");
        }
        Map<String, Object> sort = new LinkedHashMap<String, Object>();
        sort.put("field", field);
        sort.put("direction", direction);
        sort.put("targetId", interaction.getTargetId());
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("sort", sort);
        return success(interaction, stateUpdates);
    }
}
