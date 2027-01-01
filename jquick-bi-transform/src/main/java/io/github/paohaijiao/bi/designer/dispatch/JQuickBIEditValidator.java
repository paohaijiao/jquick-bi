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

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.designer.material.JQuickBIDesignerMaterials;
import io.github.paohaijiao.bi.designer.placement.JQuickBIPlacementValidator;

import java.util.Map;

/**
 * 编辑命令服务端校验。拦截危险参数、版本冲突、循环嵌套与未授权能力。
 *
 * <p>线程安全：静态入口，不持有可变共享状态。</p>
 */
public final class JQuickBIEditValidator {

    private JQuickBIEditValidator() {
    }

    /**
     * 校验命令
     */
    public static void validate(JQuickEditCommand command, JQuickCanvas canvas, io.github.paohaijiao.bi.core.context.JQuickBIContext context) {
        if (command == null || canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令与画布不能为 null");
        }
        if (command.getCanvasId() != null && canvas.getId() != null
                && !command.getCanvasId().equals(canvas.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "编辑命令画布标识不匹配: " + command.getCanvasId());
        }
        JQuickBIEditValidator.checkValues("beforeValue", command.getBeforeValue());
        JQuickBIEditValidator.checkValues("afterValue", command.getAfterValue());
        JQuickBIPlacementValidator.validateVersion(canvas, command.getCanvasVersion());
        JQuickBIPlacementValidator.validateNesting(canvas, command.getElementId(), command.getParentId());
        if (context != null) {
            Map<String, Object> element = elementSpec(command.getAfterValue());
            if (element == null) {
                element = command.getAfterValue();
            }
            JQuickBIDesignerMaterials.checkSpec(element, context);
        }
    }

    /**
     * 校验文本与映射中是否含危险片段
     */
    public static void checkValues(String name, Map<String, Object> values) {
        if (values == null) {
            return;
        }
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            checkValue(name + "." + entry.getKey(), entry.getValue(), 0);
        }
    }

    private static Map<String, Object> elementSpec(Map<String, Object> values) {
        Object element = values.get("element");
        return element instanceof Map ? (Map<String, Object>) element : null;
    }

    private static void checkValue(String name, Object value, int depth) {
        if (depth > 8 || value == null) {
            return;
        }
        if (value instanceof CharSequence) {
            String text = value.toString().toLowerCase();
            if (text.contains("<script") || text.contains("javascript:") || text.contains("onerror=") || text.contains("onload=") || text.contains("vbscript:")) {
                throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "编辑参数包含危险内容: " + name);
            }
            return;
        }
        if (value instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                checkValue(name + "." + entry.getKey(), entry.getValue(), depth + 1);
            }
            return;
        }
        if (value instanceof Iterable) {
            int index = 0;
            for (Object item : (Iterable<?>) value) {
                checkValue(name + "[" + index + "]", item, depth + 1);
                index++;
            }
        }
    }
}
