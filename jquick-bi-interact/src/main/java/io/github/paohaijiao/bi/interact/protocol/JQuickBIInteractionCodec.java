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
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 交互协议编解码。序列化结果供服务端鉴权、审计与请求传输使用，不写入凭证字段。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBIInteractionCodec {

    private JQuickBIInteractionCodec() {
    }

    /**
     * 序列化交互协议
     */
    public static String serialize(JQuickInteraction interaction) {
        if (interaction == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互实例不能为 null");
        }
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("id", interaction.getId());
        payload.put("type", interaction.getType() == null ? null : interaction.getType().name());
        payload.put("targetId", interaction.getTargetId());
        payload.put("sourceCanvasId", interaction.getSourceCanvasId());
        payload.put("canvasVersion", interaction.getCanvasVersion());
        payload.put("traceId", interaction.getTraceId());
        payload.put("params", interaction.getParams());
        payload.put("editCommand", interaction.getEditCommand());
        payload.put("contextRef", contextRef(interaction.getBiContext()));
        return JQuickJsonUtils.toJson(payload);
    }

    /**
     * 从 JSON 还原交互协议，并绑定本次请求的 BI 上下文
     */
    public static JQuickInteraction deserialize(String json, JQuickBIContext context) {
        JQuickInteraction interaction = JQuickJsonUtils.fromJson(json, JQuickInteraction.class);
        if (interaction == null) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "交互请求解析结果为空");
        }
        interaction.setBiContext(context);
        return interaction;
    }

    /**
     * 生成审计记录使用的安全映射
     */
    public static Map<String, Object> toAuditMap(JQuickInteraction interaction) {
        if (interaction == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互实例不能为 null");
        }
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("id", interaction.getId());
        result.put("type", interaction.getType() == null ? null : interaction.getType().name());
        result.put("targetId", interaction.getTargetId());
        result.put("sourceCanvasId", interaction.getSourceCanvasId());
        result.put("canvasVersion", interaction.getCanvasVersion());
        result.put("traceId", interaction.getTraceId());
        result.put("params", safeValue(interaction.getParams()));
        result.put("contextRef", contextRef(interaction.getBiContext()));
        return result;
    }

    private static Map<String, Object> contextRef(JQuickBIContext context) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        if (context == null) {
            return result;
        }
        putIfPresent(result, "tenantId", context.getTenantId());
        putIfPresent(result, "userId", context.getUserId());
        putIfPresent(result, "traceId", context.getTraceId());
        return result;
    }

    private static void putIfPresent(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value);
        }
    }

    private static Object safeValue(Object value) {
        if (value == null || value instanceof String || value instanceof Number
                || value instanceof Boolean || value instanceof Character) {
            return value;
        }
        if (value instanceof Map<?, ?>) {
            Map<String, Object> result = new LinkedHashMap<String, Object>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                result.put(String.valueOf(entry.getKey()), safeValue(entry.getValue()));
            }
            return result;
        }
        if (value instanceof Collection<?>) {
            List<Object> result = new ArrayList<Object>();
            for (Object item : (Collection<?>) value) {
                result.add(safeValue(item));
            }
            return result;
        }
        if (value.getClass().isArray()) {
            List<Object> result = new ArrayList<Object>();
            int length = java.lang.reflect.Array.getLength(value);
            for (int i = 0; i < length; i++) {
                result.add(safeValue(java.lang.reflect.Array.get(value, i)));
            }
            return result;
        }
        return value.getClass().getName();
    }
}
