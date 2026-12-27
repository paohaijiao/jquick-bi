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
package io.github.paohaijiao.bi.server.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickScheduledTask;
import io.github.paohaijiao.bi.core.ops.JQuickTaskStatus;
import io.github.paohaijiao.bi.core.spi.infra.JQuickScheduler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * 基于 JDK 调度线程池的调度器。任务失败记录审计，不影响容器主流程。
 */
public class JQuickBIScheduler implements JQuickScheduler {

    private final Map<String, JQuickScheduledTask> tasks = new ConcurrentHashMap<String, JQuickScheduledTask>();

    private final Map<String, JQuickBITaskHandler> handlers = new ConcurrentHashMap<String, JQuickBITaskHandler>();

    private final Map<String, ScheduledFuture<?>> futures = new ConcurrentHashMap<String, ScheduledFuture<?>>();

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private final JQuickBIAuditService auditService;

    /**
     * 供 SPI 加载器实例化的构造方法。
     */
    public JQuickBIScheduler() {
        this(new JQuickBIAuditService());
    }

    public JQuickBIScheduler(JQuickBIAuditService auditService) {
        this.auditService = auditService == null ? new JQuickBIAuditService() : auditService;
    }

    private static long fixedDelayMillis(JQuickScheduledTask task) {
        Object value = task.getParams().get("fixedDelayMillis");
        if (value == null) {
            return 60000L;
        }
        try {
            long parsed = Long.parseLong(String.valueOf(value));
            return parsed > 0 ? parsed : 60000L;
        } catch (NumberFormatException failure) {
            return 60000L;
        }
    }

    /**
     * 注册任务执行体。
     */
    public void registerHandler(String key, JQuickBITaskHandler handler) {
        if (key == null || key.trim().isEmpty() || handler == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "任务执行体标识与实现不能为空");
        }
        handlers.put(key, handler);
    }

    @Override
    public void register(JQuickScheduledTask task) {
        if (task == null || task.getId() == null || task.getHandlerKey() == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "任务定义不完整");
        }
        if (!handlers.containsKey(task.getHandlerKey())) {
            throw JQuickBIException.of(JQuickErrorCode.SCHEDULE_FAILED,
                    "任务执行体未注册: " + task.getHandlerKey());
        }
        cancel(task.getId());
        task.setStatus(JQuickTaskStatus.NEW);
        tasks.put(task.getId(), task);
        long delay = fixedDelayMillis(task);
        ScheduledFuture<?> future = executor.scheduleWithFixedDelay(() -> safeRun(task.getId()), delay, delay, TimeUnit.MILLISECONDS);
        futures.put(task.getId(), future);
    }

    @Override
    public void unregister(String taskId) {
        if (taskId == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "任务标识不能为空");
        }
        cancel(taskId);
        tasks.remove(taskId);
    }

    @Override
    public void trigger(String taskId) {
        JQuickScheduledTask task = require(taskId);
        run(task.getId());
    }

    @Override
    public JQuickScheduledTask status(String taskId) {
        return taskId == null ? null : tasks.get(taskId);
    }

    @Override
    public List<JQuickScheduledTask> list() {
        return Collections.unmodifiableList(new ArrayList<JQuickScheduledTask>(tasks.values()));
    }

    /**
     * 停止调度器并释放线程池。
     */
    public void shutdown() {
        for (ScheduledFuture<?> future : futures.values()) {
            future.cancel(false);
        }
        futures.clear();
        executor.shutdownNow();
    }

    private void safeRun(String taskId) {
        try {
            run(taskId);
        } catch (RuntimeException failure) {
            // 异常已在 run 内记录，避免调度线程终止
        }
    }

    private void run(String taskId) {
        JQuickScheduledTask task = require(taskId);
        JQuickBITaskHandler handler = handlers.get(task.getHandlerKey());
        task.setStatus(JQuickTaskStatus.RUNNING);
        try {
            handler.execute(task);
            task.setStatus(JQuickTaskStatus.SUCCESS);
            task.setLastRunAt(System.currentTimeMillis());
        } catch (RuntimeException failure) {
            task.setStatus(JQuickTaskStatus.FAILED);
            task.setLastRunAt(System.currentTimeMillis());
            auditService.record("schedule.failed", taskId, failure.getMessage(), null, Collections.<String, Object>singletonMap("handler", task.getHandlerKey()));
            throw JQuickBIException.of(JQuickErrorCode.SCHEDULE_FAILED, "任务执行失败: " + taskId);
        }
    }

    private JQuickScheduledTask require(String taskId) {
        JQuickScheduledTask task = taskId == null ? null : tasks.get(taskId);
        if (task == null) {
            throw JQuickBIException.of(JQuickErrorCode.SCHEDULE_FAILED, "任务不存在: " + taskId);
        }
        return task;
    }

    private void cancel(String taskId) {
        ScheduledFuture<?> future = futures.remove(taskId);
        if (future != null) {
            future.cancel(false);
        }
    }
}
