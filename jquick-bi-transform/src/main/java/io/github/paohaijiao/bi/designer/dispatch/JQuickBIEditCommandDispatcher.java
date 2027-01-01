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
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.interact.JQuickEditCommandHandler;

import java.util.Optional;

/**
 * 编辑命令分发入口。命令类型到处理器的映射通过 core SPI 完成。
 *
 * <p>线程安全：静态入口，不持有可变共享状态。</p>
 */
public final class JQuickBIEditCommandDispatcher {

    private JQuickBIEditCommandDispatcher() {
    }

    /**
     * 校验并执行命令
     */
    public static void execute(JQuickEditCommand command, JQuickCanvas canvas, JQuickBIContext context) {
        JQuickBIEditValidator.validate(command, canvas, context);
        Optional<JQuickEditCommandHandler> candidate = JQuickSpiRegistry.highest(JQuickEditCommandHandler.class, handler -> handler != null && handler.supports(command.getCommandType()));
        if (candidate == null || !candidate.isPresent()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "未注册编辑命令处理器: " + command.getCommandType());
        }
        candidate.get().execute(command, canvas, context);
    }
}
