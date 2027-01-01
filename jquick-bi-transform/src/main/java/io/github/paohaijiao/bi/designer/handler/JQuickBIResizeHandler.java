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
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;
import io.github.paohaijiao.bi.core.spi.interact.JQuickEditCommandHandler;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;

import java.util.Map;

/**
 * 缩放元素命令处理器。
 */
public final class JQuickBIResizeHandler extends JQuickBIEditHandlerSupport implements JQuickEditCommandHandler {

    /**
     * 创建处理器。
     */
    public JQuickBIResizeHandler() {
        super("jquick-designer-resize", JQuickEditCommandType.RESIZE);
    }

    @Override
    public void execute(JQuickEditCommand command, JQuickCanvas canvas, JQuickBIContext context) {
        JQuickCanvasElement element = requireEditable(canvas, command.getElementId());
        int originalWidth = element.getWidth();
        int originalHeight = element.getHeight();
        Map<String, Object> values = command.getAfterValue();
        int width = JQuickBIEditCommandFactory.integer(values, "width", originalWidth);
        int height = JQuickBIEditCommandFactory.integer(values, "height", originalHeight);
        element.setWidth(width);
        element.setHeight(height);
        try {
            validatePlacement(element, canvas);
        } catch (RuntimeException failure) {
            element.setWidth(originalWidth);
            element.setHeight(originalHeight);
            throw failure;
        }
        canvas.updateElement(element);
    }
}
