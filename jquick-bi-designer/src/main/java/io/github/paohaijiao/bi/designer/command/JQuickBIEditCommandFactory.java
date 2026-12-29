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
package io.github.paohaijiao.bi.designer.command;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 编辑命令构造与反向命令生成。命令复用交互协议，不新增平行结构。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBIEditCommandFactory {

    /**
     * 元素描述键。
     */
    public static final String ELEMENT_SPEC = "element";

    private JQuickBIEditCommandFactory() {
    }

    /**
     * 构造编辑命令
     */
    public static JQuickEditCommand create(String canvasId, String elementId, JQuickEditCommandType commandType, Map<String, Object> before, Map<String, Object> after, String operator, long version) {
        JQuickEditCommand command = new JQuickEditCommand();
        command.setId(UUID.randomUUID().toString());
        command.setCommandType(commandType);
        command.setCanvasId(canvasId);
        command.setElementId(elementId);
        command.setBeforeValue(before == null ? new LinkedHashMap<String, Object>() : before);
        command.setAfterValue(after == null ? new LinkedHashMap<String, Object>() : after);
        command.setCanvasVersion(version);
        command.setOperator(operator);
        command.setTimestamp(System.currentTimeMillis());
        return command;
    }

    /**
     * 构造编辑交互
     */
    public static JQuickInteraction toInteraction(JQuickEditCommand command, JQuickBIContext context) {
        if (command == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令不能为 null");
        }
        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setId(UUID.randomUUID().toString());
        interaction.setType(JQuickInteractionType.EDIT);
        interaction.setTargetId(command.getElementId());
        interaction.setSourceCanvasId(command.getCanvasId());
        interaction.setCanvasVersion(command.getCanvasVersion());
        interaction.setTraceId(UUID.randomUUID().toString());
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("editCommand", command);
        interaction.setParams(params);
        interaction.setEditCommand(command);
        interaction.setBiContext(context);
        return interaction;
    }

    /**
     * 生成反向命令。撤销与重做都通过新命令提交服务端
     */
    public static JQuickEditCommand reverse(JQuickEditCommand command) {
        if (command == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令不能为 null");
        }
        JQuickEditCommand reverse = create(command.getCanvasId(), command.getElementId(),
                reverseType(command.getCommandType()), command.getAfterValue(),
                command.getBeforeValue(), command.getOperator(), command.getCanvasVersion());
        reverse.setParentId(command.getParentId());
        reverse.setIndex(command.getIndex());
        return reverse;
    }

    /**
     * 生成元素描述。描述只含基础字段，由领域实现构造具体元素
     */
    public static Map<String, Object> spec(JQuickCanvasElement element) {
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布元素不能为 null");
        }
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("id", element.getId());
        result.put("elementType", element.getElementType() == null ? null : element.getElementType().name());
        result.put("x", element.getX());
        result.put("y", element.getY());
        result.put("width", element.getWidth());
        result.put("height", element.getHeight());
        result.put("zIndex", element.getzIndex());
        result.put("visible", element.isVisible());
        result.put("locked", element.isLocked());
        result.put("parentId", element.getParentId());
        result.put("styleProperties", element.getStyle() == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(element.getStyle().getProperties()));
        result.put("properties", new LinkedHashMap<String, Object>(element.getProperties()));
        result.put("binding", element.getBinding());
        return result;
    }

    /**
     * 生成画布快照
     */
    public static Map<String, Object> snapshot(JQuickCanvas canvas) {
        if (canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布不能为 null");
        }
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        Collection<JQuickCanvasElement> elements = canvas.getElements();
        if (elements != null) {
            for (JQuickCanvasElement element : elements) {
                result.put(element.getId(), spec(element));
            }
        }
        return result;
    }

    /**
     * 读取整数参数
     */
    public static int integer(Map<String, Object> values, String key, int defaultValue) {
        Object value = values == null ? null : values.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException failure) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "编辑参数不是合法整数: " + key, failure);
        }
    }

    /**
     * 读取文本参数
     */
    public static String text(Map<String, Object> values, String key) {
        Object value = values == null ? null : values.get(key);
        return value instanceof String ? (String) value : null;
    }

    /**
     * 读取布尔参数
     */
    public static boolean bool(Map<String, Object> values, String key, boolean defaultValue) {
        Object value = values == null ? null : values.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    private static JQuickEditCommandType reverseType(JQuickEditCommandType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令类型不能为 null");
        }
        switch (type) {
            case CREATE:
                return JQuickEditCommandType.DELETE;
            case DELETE:
                return JQuickEditCommandType.CREATE;
            case MOVE:
                return JQuickEditCommandType.MOVE;
            case RESIZE:
                return JQuickEditCommandType.RESIZE;
            case NEST:
                return JQuickEditCommandType.NEST;
            case REORDER:
                return JQuickEditCommandType.REORDER;
            default:
                throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "编辑命令类型未纳入反向映射: " + type.name());
        }
    }
}
