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
package io.github.paohaijiao.bi.core.spi.infra;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.ops.JQuickScheduledTask;

import java.util.List;

/**
 * 调度 SPI。实现由服务端提供，任务执行失败需记录审计且不影响容器主流程。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickScheduler {

    /**
     * 注册任务。任务标识重复时按实现策略覆盖或拒绝。
     *
     * @param task 调度任务，不可为 null
     * @throws JQuickBIException 任务定义非法
     */
    void register(JQuickScheduledTask task);

    /**
     * 注销任务。
     *
     * @param taskId 任务标识
     */
    void unregister(String taskId);

    /**
     * 手动触发任务。
     *
     * @param taskId 任务标识
     * @throws JQuickBIException 任务不存在或执行失败
     */
    void trigger(String taskId);

    /**
     * 查询任务状态。
     *
     * @param taskId 任务标识
     * @return 任务定义与状态，不存在返回 null
     */
    JQuickScheduledTask status(String taskId);

    /**
     * 返回已注册任务清单。
     *
     * @return 任务清单
     */
    List<JQuickScheduledTask> list();
}
