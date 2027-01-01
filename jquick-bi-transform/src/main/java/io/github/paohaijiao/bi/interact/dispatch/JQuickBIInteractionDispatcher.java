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

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.spi.interact.JQuickInteractionHandler;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 交互分发器。按交互类型选择最高优先级处理器，并对同一追踪标识的请求做幂等处理。
 *
 * <p>线程安全：处理器清单与幂等缓存均可并发读取；重新加载处理器时替换不可变快照。</p>
 */
public final class JQuickBIInteractionDispatcher {

    private final JQuickBIInteractionIdempotency idempotency;

    private volatile List<JQuickInteractionHandler> handlers;

    /**
     * 创建默认分发器。
     */
    public JQuickBIInteractionDispatcher() {
        this(new JQuickBIInteractionIdempotency());
    }

    /**
     * 创建带自定义幂等缓存的分发器
     */
    public JQuickBIInteractionDispatcher(JQuickBIInteractionIdempotency idempotency) {
        if (idempotency == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "幂等缓存不能为 null");
        }
        this.idempotency = idempotency;
        this.handlers = Collections.unmodifiableList(new ArrayList<JQuickInteractionHandler>(JQuickSpiRegistry.byPriority(JQuickInteractionHandler.class)));
    }

    /**
     * 分发交互协议
     */
    public JQuickInteractionResult dispatch(JQuickInteraction interaction, JQuickBIContext context) {
        if (interaction == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互协议与上下文均不能为 null");
        }
        try {
            JQuickBIInteractionValidator.validate(interaction, context);
        } catch (JQuickBIException failure) {
            return JQuickBIInteractionResults.rejected(interaction, failure.getDetail());
        }
        final String key = idempotencyKey(interaction, context);
        final String fingerprint = fingerprint(interaction);
        return idempotency.getOrCompute(key, fingerprint,
                new java.util.concurrent.Callable<JQuickInteractionResult>() {
                    @Override
                    public JQuickInteractionResult call() {
                        return invoke(interaction, context);
                    }
                });
    }

    /**
     * 返回当前处理器快照
     */
    public List<JQuickInteractionHandler> handlers() {
        return handlers;
    }

    /**
     * 重新加载处理器注册。
     */
    public void reload() {
        JQuickSpiRegistry.reload(JQuickInteractionHandler.class);
        handlers = Collections.unmodifiableList(new ArrayList<JQuickInteractionHandler>(JQuickSpiRegistry.byPriority(JQuickInteractionHandler.class)));
    }

    private JQuickInteractionResult invoke(JQuickInteraction interaction, JQuickBIContext context) {
        JQuickInteractionHandler handler = resolve(interaction);
        if (handler == null) {
            return JQuickBIInteractionResults.rejected(interaction, "未注册交互处理器: " + interaction.getType().name());
        }
        JQuickInteractionResult result;
        try {
            result = handler.handle(interaction, context);
        } catch (JQuickBIException failure) {
            return JQuickBIInteractionResults.rejected(interaction, failure.getDetail());
        } catch (RuntimeException failure) {
            return JQuickBIInteractionResults.rejected(interaction, "交互处理失败");
        }
        if (result == null) {
            return JQuickBIInteractionResults.rejected(interaction, "交互处理器未返回结果");
        }
        if (result.getTraceId() == null) {
            result.setTraceId(interaction.getTraceId());
        }
        if (result.getId() == null) {
            result.setId(interaction.getId() == null ? null : interaction.getId() + ":result");
        }
        return result;
    }

    private JQuickInteractionHandler resolve(JQuickInteraction interaction) {
        for (JQuickInteractionHandler handler : handlers) {
            if (handler.supports(interaction.getType())) {
                return handler;
            }
        }
        return null;
    }

    private String idempotencyKey(JQuickInteraction interaction, JQuickBIContext context) {
        StringBuilder key = new StringBuilder();
        key.append(context.getTenantId() == null ? "" : context.getTenantId()).append('|');
        key.append(context.getUserId() == null ? "" : context.getUserId()).append('|');
        key.append(interaction.getTraceId());
        return key.toString();
    }

    private String fingerprint(JQuickInteraction interaction) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("type", interaction.getType().name());
        payload.put("targetId", interaction.getTargetId());
        payload.put("canvasVersion", interaction.getCanvasVersion());
        payload.put("params", interaction.getParams());
        payload.put("editCommand", interaction.getEditCommand());
        return JQuickJsonUtils.toJson(payload);
    }
}
