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

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;

/**
 * 交互处理 SPI。按交互类型注册实现，新增类型无需改动核心与服务端。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickInteractionHandler {

    /**
     * 返回处理器标识。
     *
     * @return 处理器标识
     */
    String getId();

    /**
     * 判断是否支持该交互类型。
     *
     * @param type 交互类型
     * @return 支持返回 true
     */
    boolean supports(JQuickInteractionType type);

    /**
     * 处理交互。
     *
     * @param interaction 交互协议，不可为 null
     * @param context     BI 上下文，不可为 null
     * @return 处理结果
     * @throws JQuickBIException 参数非法、权限不足或处理失败
     */
    JQuickInteractionResult handle(JQuickInteraction interaction, JQuickBIContext context);
}
