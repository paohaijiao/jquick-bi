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
package io.github.paohaijiao.bi.designer.handler;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.spi.element.JQuickCanvasElementFactory;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;
import io.github.paohaijiao.bi.designer.placement.JQuickBIPlacementValidator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 编辑处理器公共方法。处理器只通过 core 接口修改画布。
 */
public abstract class JQuickBIEditHandlerSupport {

    private final JQuickEditCommandType type;

    private final String id;

    /**
     * 构造处理器基类。
     */
    protected JQuickBIEditHandlerSupport(String id, JQuickEditCommandType type) {
        if (id == null || id.trim().isEmpty() || type == null) {
            throw new IllegalArgumentException("处理器标识与命令类型不能为 null");
        }
        this.id = id;
        this.type = type;
    }

    /**
     * 返回处理器标识
     */
    public final String getId() {
        return id;
    }

    /**
     * 判断是否支持命令类型
     */
    public final boolean supports(JQuickEditCommandType commandType) {
        return type == commandType;
    }

    /**
     * 返回支持的命令类型
     */
    protected final JQuickEditCommandType type() {
        return type;
    }

    /**
     * 返回画布元素，不存在或锁定时拒绝
     */
    protected final JQuickCanvasElement requireEditable(JQuickCanvas canvas, String elementId) {
        JQuickCanvasElement element = canvas.getElement(elementId);
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "画布元素不存在: " + elementId);
        }
        if (element.isLocked()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "元素已锁定: " + elementId);
        }
        return element;
    }

    /**
     * 通过元素构造 SPI 重建元素。用于修改 core 接口未暴露 setter 的字段
     */
    protected final JQuickCanvasElement createElement(Map<String, Object> spec) {
        Optional<JQuickCanvasElementFactory> factory =
                JQuickSpiRegistry.highest(JQuickCanvasElementFactory.class);
        if (factory == null || !factory.isPresent()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "未注册画布元素构造实现");
        }
        return factory.get().create(spec);
    }

    /**
     * 合并元素当前描述与命令变更
     */
    protected final Map<String, Object> mergedSpec(JQuickCanvasElement element, Map<String, Object> changes) {
        Map<String, Object> spec = JQuickBIEditCommandFactory.spec(element);
        if (changes != null) {
            spec.putAll(changes);
        }
        return new LinkedHashMap<String, Object>(spec);
    }

    /**
     * 读取命令中的目标元素描述
     */
    @SuppressWarnings("unchecked")
    protected final Map<String, Object> commandSpec(JQuickEditCommand command) {
        Object element = command.getAfterValue().get(JQuickBIEditCommandFactory.ELEMENT_SPEC);
        if (element instanceof Map) {
            return new LinkedHashMap<String, Object>((Map<String, Object>) element);
        }
        return null;
    }

    /**
     * 校验元素在画布中的放置位置
     */
    protected final void validatePlacement(JQuickCanvasElement element, JQuickCanvas canvas) {
        JQuickBIPlacementValidator.validate(element, canvas, null);
    }
}
