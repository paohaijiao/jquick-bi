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

import io.github.paohaijiao.bi.core.interact.JQuickInteraction;

/**
 * 编辑命令提交入口。设计器只生成交互，提交与持久化由服务端编排
 */
public interface JQuickBIEditSubmitter {

    /**
     * 返回提交时画布的最新版本。命令栈在提交前用它刷新命令版本
     */
    default long currentCanvasVersion() {
        return 0L;
    }

    /**
     * 提交编辑交互
     */
    void submit(JQuickInteraction interaction);
}
