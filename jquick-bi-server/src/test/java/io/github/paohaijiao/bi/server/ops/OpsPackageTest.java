/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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

package io.github.paohaijiao.bi.server.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickScheduledTask;
import io.github.paohaijiao.bi.core.ops.JQuickTaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/server/ops 包级业务测试：调度任务注册、触发与状态。
 */
class OpsPackageTest {

    /**
     * 校验调度器注册、触发与注销任务并更新状态。
     */
    @Test
    void schedulerRegistersTriggersAndUnregistersTask() {
        JQuickBIScheduler scheduler = new JQuickBIScheduler();
        try {
            scheduler.registerHandler("noop", task -> {
            });
            JQuickScheduledTask task = new JQuickScheduledTask();
            task.setId("task-1");
            task.setHandlerKey("noop");
            java.util.Map<String, Object> params = new java.util.LinkedHashMap<String, Object>();
            params.put("fixedDelayMillis", 3600000L);
            task.setParams(params);
            scheduler.register(task);

            assertNotNull(scheduler.status("task-1"));
            assertEquals(1, scheduler.list().size());
            scheduler.trigger("task-1");
            assertEquals(JQuickTaskStatus.SUCCESS, scheduler.status("task-1").getStatus());

            scheduler.unregister("task-1");
            assertEquals(0, scheduler.list().size());
            assertEquals(JQuickErrorCode.SCHEDULE_FAILED,
                    assertThrows(JQuickBIException.class,
                            () -> scheduler.trigger("task-1")).getErrorCode());
        } finally {
            scheduler.shutdown();
        }
    }

    /**
     * 校验调度器拒绝未注册的任务执行体。
     */
    @Test
    void schedulerRejectsUnregisteredHandler() {
        JQuickBIScheduler scheduler = new JQuickBIScheduler();
        try {
            JQuickScheduledTask task = new JQuickScheduledTask();
            task.setId("task-x");
            task.setHandlerKey("missing");
            assertEquals(JQuickErrorCode.SCHEDULE_FAILED,
                    assertThrows(JQuickBIException.class,
                            () -> scheduler.register(task)).getErrorCode());
        } finally {
            scheduler.shutdown();
        }
    }
}
