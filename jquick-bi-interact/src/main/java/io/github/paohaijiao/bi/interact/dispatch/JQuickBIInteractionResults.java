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
package io.github.paohaijiao.bi.interact.dispatch;

import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 交互结果构造入口。处理器与分发器共用，保证结果标识与追踪标识一致。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBIInteractionResults {

    private JQuickBIInteractionResults() {
    }

    /**
     * 构造成功结果
     */
    public static JQuickInteractionResult create(JQuickInteraction interaction, JQuickInteractionStatus status, Map<String, Object> stateUpdates, List<JQuickHtmlNode> nodes, String message) {
        JQuickInteractionResult result = new JQuickInteractionResult();
        result.setId(interaction.getId() == null ? null : interaction.getId() + ":result");
        result.setStatus(status);
        result.setTraceId(interaction.getTraceId());
        result.setStateUpdates(stateUpdates == null ? Collections.<String, Object>emptyMap() : stateUpdates);
        result.setNodes(nodes == null ? Collections.<JQuickHtmlNode>emptyList() : new ArrayList<JQuickHtmlNode>(nodes));
        result.setMessage(message);
        return result;
    }

    /**
     * 构造成功结果
     */
    public static JQuickInteractionResult success(JQuickInteraction interaction, Map<String, Object> stateUpdates) {
        return create(interaction, JQuickInteractionStatus.SUCCESS, stateUpdates, Collections.<JQuickHtmlNode>emptyList(), null);
    }

    /**
     * 构造拒绝结果
     */
    public static JQuickInteractionResult rejected(JQuickInteraction interaction, String message) {
        Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();
        stateUpdates.put("rejected", Boolean.TRUE);
        return create(interaction, JQuickInteractionStatus.REJECTED, stateUpdates, Collections.<JQuickHtmlNode>emptyList(), message);
    }
}
