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

import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.interact.JQuickInteractionHandler;
import io.github.paohaijiao.bi.interact.dispatch.JQuickBIInteractionResults;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionSecurity;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 交互处理器基类。统一处理类型匹配、结果构造与重定向参数。
 *
 * <p>线程安全：子类需保持无状态或线程安全。</p>
 */
public abstract class JQuickBIAbstractHandler implements JQuickInteractionHandler {

    private final String id;

    private final JQuickInteractionType type;

    /**
     * 构造处理器
     */
    protected JQuickBIAbstractHandler(String id, JQuickInteractionType type) {
        if (id == null || id.trim().isEmpty() || type == null) {
            throw new IllegalArgumentException("处理器标识与类型不能为空");
        }
        this.id = id;
        this.type = type;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public boolean supports(JQuickInteractionType candidate) {
        return type == candidate;
    }

    /**
     * 返回当前处理器负责的交互类型
     */
    protected JQuickInteractionType type() {
        return type;
    }

    /**
     * 构造成功结果
     */
    protected JQuickInteractionResult success(JQuickInteraction interaction, Map<String, Object> stateUpdates) {
        return result(interaction, JQuickInteractionStatus.SUCCESS,
                stateUpdates, Collections.<JQuickHtmlNode>emptyList(), null);
    }

    /**
     * 构造带局部节点的结果
     */
    protected JQuickInteractionResult partial(JQuickInteraction interaction, Map<String, Object> stateUpdates, List<JQuickHtmlNode> nodes) {
        return result(interaction, JQuickInteractionStatus.SUCCESS, stateUpdates, nodes, null);
    }

    /**
     * 构造指定状态的结
     */
    protected JQuickInteractionResult result(JQuickInteraction interaction, JQuickInteractionStatus status, Map<String, Object> stateUpdates, List<JQuickHtmlNode> nodes, String message) {
        JQuickInteractionResult result = JQuickBIInteractionResults.create(interaction, status, stateUpdates, nodes, message);
        Object redirect = interaction.getParams().get("redirectUrl");
        if (redirect instanceof String && !((String) redirect).trim().isEmpty()) {
            result.setStatus(JQuickInteractionStatus.REDIRECT);
            result.setRedirectUrl(JQuickBIInteractionSecurity.requireRedirectUrl((String) redirect));
        }
        return result;
    }

    /**
     * 返回文本参数
     */
    protected String text(Map<String, Object> params, String key) {
        Object value = params.get(key);
        return value instanceof String ? (String) value : null;
    }

    /**
     * 返回整数参数
     */
    protected int integer(Map<String, Object> params, String key, int defaultValue) {
        return JQuickBIInteractionSecurity.parseInteger(params.get(key), key, defaultValue);
    }
}
