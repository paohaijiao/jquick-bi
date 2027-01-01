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
package io.github.paohaijiao.bi.designer.state;

import io.github.paohaijiao.bi.core.interact.JQuickDragState;
import lombok.Data;

/**
 * 拖拽状态迁移记录。
 *
 * <p>线程安全：实例不可变。</p>
 */
@Data
public final class JQuickBIDragTransition {

    private final JQuickDragState from;

    private final JQuickDragState to;

    private final String reason;

    private final long timestamp;

    /**
     * 构造迁移记录
     */
    public JQuickBIDragTransition(JQuickDragState from, JQuickDragState to, String reason, long timestamp) {
        this.from = from;
        this.to = to;
        this.reason = reason;
        this.timestamp = timestamp;
    }

}
