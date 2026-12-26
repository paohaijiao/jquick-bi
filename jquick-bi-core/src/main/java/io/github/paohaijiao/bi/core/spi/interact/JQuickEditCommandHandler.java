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
package io.github.paohaijiao.bi.core.spi.interact;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommandType;

/**
 * 编辑命令处理 SPI。编辑交互由统一入口按命令类型选择实现。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickEditCommandHandler {

    /**
     * 返回处理器标识。
     *
     * @return 处理器标识
     */
    String getId();

    /**
     * 判断是否处理该命令类型。
     *
     * @param commandType 命令类型
     * @return 处理返回 true
     */
    boolean supports(JQuickEditCommandType commandType);

    /**
     * 执行命令。实现通过画布接口完成领域变更。
     *
     * @param command 编辑命令，不可为 null
     * @param canvas  目标画布，不可为 null
     * @param context BI 上下文，不可为 null
     * @throws JQuickBIException 参数非法、版本冲突或命令执行失败
     */
    void execute(JQuickEditCommand command, JQuickCanvas canvas, JQuickBIContext context);
}
