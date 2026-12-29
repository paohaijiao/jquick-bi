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
import io.github.paohaijiao.bi.core.spi.interact.JQuickEditCommandHandler;
import io.github.paohaijiao.bi.designer.placement.JQuickBIPlacementValidator;

import java.util.Map;

/**
 * 创建元素命令处理器。
 */
public final class JQuickBICreateHandler extends JQuickBIEditHandlerSupport implements JQuickEditCommandHandler {

    /**
     * 创建处理器。
     */
    public JQuickBICreateHandler() {
        super("jquick-designer-create", JQuickEditCommandType.CREATE);
    }

    @Override
    public void execute(JQuickEditCommand command, JQuickCanvas canvas, JQuickBIContext context) {
        Map<String, Object> spec = commandSpec(command);
        if (spec == null) {
            spec = command.getAfterValue();
        }
        Object id = spec.get("id");
        if (id == null || String.valueOf(id).trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "创建命令缺少元素标识");
        }
        if (canvas.getElement(String.valueOf(id)) != null) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "画布元素标识已存在: " + id);
        }
        JQuickBIPlacementValidator.validateNesting(canvas, String.valueOf(id), io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory.text(spec, "parentId"));
        JQuickCanvasElement element = createElement(spec);
        validatePlacement(element, canvas);
        canvas.addElement(element);
    }
}
