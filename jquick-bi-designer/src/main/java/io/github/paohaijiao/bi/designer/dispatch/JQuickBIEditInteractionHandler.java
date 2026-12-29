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
package io.github.paohaijiao.bi.designer.dispatch;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.spi.interact.JQuickInteractionHandler;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * edit 交互处理器。设计器把命令放入统一交互协议，由服务端重新执行并持久化。
 */
@Priority(100)
public final class JQuickBIEditInteractionHandler implements JQuickInteractionHandler {

    /**
     * 画布上下文变量与属性名。
     */
    public static final String CANVAS_KEY = "canvas";

    @Override
    public String getId() {
        return "jquick-designer-edit";
    }

    @Override
    public boolean supports(JQuickInteractionType type) {
        return type == JQuickInteractionType.EDIT;
    }

    @Override
    public JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context) {
        if (interaction == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互与上下文不能为 null");
        }
        if (!supports(interaction.getType())) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "交互类型不是 edit");
        }
        JQuickCanvas canvas = canvas(context);
        JQuickEditCommand command = command(interaction);
        JQuickBIEditCommandDispatcher.execute(command, canvas, context);
        JQuickInteractionResult result = new JQuickInteractionResult();
        result.setId(UUID.randomUUID().toString());
        result.setStatus(JQuickInteractionStatus.SUCCESS);
        result.setTraceId(interaction.getTraceId());
        Map<String, Object> updates = new LinkedHashMap<String, Object>();
        updates.put("canvasId", canvas.getId());
        updates.put("canvasVersion", canvas.getVersion());
        updates.put("commandId", command.getId());
        updates.put("commandType", command.getCommandType().name());
        updates.put("elementId", command.getElementId());
        updates.put("applied", Boolean.TRUE);
        result.setStateUpdates(updates);
        result.setMessage("编辑命令已执行");
        return result;
    }

    private static JQuickCanvas canvas(JQuickBIContext context) {
        Object value = context.getAttribute(CANVAS_KEY);
        if (value == null) {
            value = context.getVariable(CANVAS_KEY);
        }
        if (!(value instanceof JQuickCanvas)) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "上下文未提供目标画布");
        }
        return (JQuickCanvas) value;
    }

    private static JQuickEditCommand command(JQuickInteraction interaction) {
        if (interaction.getEditCommand() != null) {
            return interaction.getEditCommand();
        }
        Object value = interaction.getParams().get("editCommand");
        if (value instanceof JQuickEditCommand) {
            return (JQuickEditCommand) value;
        }
        if (value != null) {
            return JQuickJsonUtils.fromJson(JQuickJsonUtils.toJson(value), JQuickEditCommand.class);
        }
        throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "edit 交互缺少编辑命令");
    }
}
