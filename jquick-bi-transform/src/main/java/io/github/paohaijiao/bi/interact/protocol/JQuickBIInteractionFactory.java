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
package io.github.paohaijiao.bi.interact.protocol;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 交互协议构造入口。浏览器事件与设计器编辑命令均从这里生成统一交互。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBIInteractionFactory {

    private JQuickBIInteractionFactory() {
    }

    /**
     * 生成交互实例
     */
    public static JQuickInteraction create(JQuickInteractionType type, String targetId, JQuickBIContext context, Map<String, Object> params) {
        return create(UUID.randomUUID().toString(), type, targetId, context, params);
    }

    /**
     * 生成指定追踪标识的交互实例。

     */
    public static JQuickInteraction create(String traceId, JQuickInteractionType type, String targetId, JQuickBIContext context, Map<String, Object> params) {
        if (traceId == null || traceId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "追踪标识不能为空");
        }
        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setId(UUID.randomUUID().toString());
        interaction.setType(type);
        interaction.setTargetId(targetId);
        interaction.setTraceId(traceId);
        interaction.setBiContext(context);
        interaction.setParams(withEnvelope(params));
        return interaction;
    }

    /**
     * 从浏览器事件字段生成交互实例
     */
    public static JQuickInteraction fromEvent(String typeName, String targetId, JQuickBIContext context, Map<String, Object> params) {
        return create(parseType(typeName), targetId, context, params);
    }

    /**
     * 生成编辑交互。命令由编辑态模块实现并注册处理器，本类只完成封装
     */
    public static JQuickInteraction edit(String targetId, JQuickEditCommand editCommand, JQuickBIContext context) {
        if (editCommand == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令不能为 null");
        }
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("editCommand", editCommand);
        JQuickInteraction interaction = create(JQuickInteractionType.EDIT, targetId, context, params);
        interaction.setEditCommand(editCommand);
        return interaction;
    }

    /**
     * 解析交互类型名称
     */
    public static JQuickInteractionType parseType(String typeName) {
        if (typeName == null || typeName.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互类型名称不能为空");
        }
        String normalized = typeName.trim().replace("-", "_").toUpperCase();
        try {
            return JQuickInteractionType.valueOf(normalized);
        } catch (IllegalArgumentException failure) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "交互类型不受支持: " + typeName, failure);
        }
    }

    private static Map<String, Object> withEnvelope(Map<String, Object> source) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        if (source != null) {
            result.putAll(source);
        }
        return result;
    }
}
