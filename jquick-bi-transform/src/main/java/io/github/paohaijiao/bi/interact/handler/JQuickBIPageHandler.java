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
import java.util.Map;

/**
 * 分页交互处理器。页码越界时回退到合法范围，不向上游抛出越界错误。
 */
@Priority(100)
public final class JQuickBIPageHandler extends JQuickBIAbstractHandler {

    /**
     * 创建分页处理器。
     */
    public JQuickBIPageHandler() {
        super("jquick-page-handler", JQuickInteractionType.PAGE);
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        Map<String, Object> params = interaction.getParams();
        int pageNo = JQuickBIInteractionSecurity.parseInteger(params.get("pageNo"), "pageNo", 1);
        int pageSize = JQuickBIInteractionSecurity.parseInteger(params.get("pageSize"), "pageSize", 20);
        long total = JQuickBIInteractionSecurity.parseLong(params.get("total"), "total", 0L);
        if (pageSize < 1) {
            pageSize = 20;
        }
        if (total < 0L) {
            total = 0L;
        }
        int totalPages = total == 0L ? 0 : (int) ((total + pageSize - 1L) / pageSize);
        int normalized = pageNo < 1 ? 1 : pageNo;
        if (totalPages == 0) {
            normalized = 1;
        } else if (normalized > totalPages) {
            normalized = totalPages;
        }
        Map<String, Object> page = new LinkedHashMap<String, Object>();
        page.put("pageNo", normalized);
        page.put("pageSize", pageSize);
        page.put("total", total);
        page.put("totalPages", totalPages);
        page.put("adjusted", normalized != pageNo);
        page.put("targetId", interaction.getTargetId());
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("page", page);
        return success(interaction, stateUpdates);
    }
}
