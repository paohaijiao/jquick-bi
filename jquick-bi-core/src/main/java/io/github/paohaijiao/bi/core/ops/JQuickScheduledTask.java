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
package io.github.paohaijiao.bi.core.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 调度任务定义。执行体通过处理器标识引用，由调度 SPI 解析执行。
 *
 * <p>线程安全：参数映射返回不可修改视图。</p>
 */
public class JQuickScheduledTask {

    private String id;

    private String name;

    private String cron;

    private String handlerKey;

    private Map<String, Object> params = new LinkedHashMap<String, Object>();

    private JQuickTaskStatus status = JQuickTaskStatus.NEW;

    private long lastRunAt;

    private long nextRunAt;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickScheduledTask() {
    }

    /**
     * 返回任务标识。
     *
     * @return 任务标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置任务标识。
     *
     * @param id 任务标识，不可为空
     */
    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "任务标识不能为空");
        }
        this.id = id;
    }

    /**
     * 返回任务名称。
     *
     * @return 任务名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置任务名称。
     *
     * @param name 任务名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回 cron 表达式。
     *
     * @return cron 表达式
     */
    public String getCron() {
        return cron;
    }

    /**
     * 设置 cron 表达式。
     *
     * @param cron cron 表达式，不可为空
     */
    public void setCron(String cron) {
        if (cron == null || cron.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "cron 表达式不能为空");
        }
        this.cron = cron;
    }

    /**
     * 返回执行体标识。
     *
     * @return 执行体标识
     */
    public String getHandlerKey() {
        return handlerKey;
    }

    /**
     * 设置执行体标识。
     *
     * @param handlerKey 执行体标识，不可为空
     */
    public void setHandlerKey(String handlerKey) {
        if (handlerKey == null || handlerKey.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "执行体标识不能为空");
        }
        this.handlerKey = handlerKey;
    }

    /**
     * 返回任务参数的不可修改视图。
     *
     * @return 任务参数
     */
    public Map<String, Object> getParams() {
        return Collections.unmodifiableMap(params);
    }

    /**
     * 设置任务参数。
     *
     * @param params 任务参数，不可为 null
     */
    public void setParams(Map<String, Object> params) {
        if (params == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "任务参数不能为 null");
        }
        this.params = new LinkedHashMap<String, Object>(params);
    }

    /**
     * 返回任务状态。
     *
     * @return 任务状态
     */
    public JQuickTaskStatus getStatus() {
        return status;
    }

    /**
     * 设置任务状态。
     *
     * @param status 任务状态，不可为 null
     */
    public void setStatus(JQuickTaskStatus status) {
        if (status == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "任务状态不能为 null");
        }
        this.status = status;
    }

    /**
     * 返回上次执行时间。
     *
     * @return 上次执行时间，Epoch 毫秒
     */
    public long getLastRunAt() {
        return lastRunAt;
    }

    /**
     * 设置上次执行时间。
     *
     * @param lastRunAt 上次执行时间
     */
    public void setLastRunAt(long lastRunAt) {
        this.lastRunAt = lastRunAt;
    }

    /**
     * 返回下次执行时间。
     *
     * @return 下次执行时间，Epoch 毫秒
     */
    public long getNextRunAt() {
        return nextRunAt;
    }

    /**
     * 设置下次执行时间。
     *
     * @param nextRunAt 下次执行时间
     */
    public void setNextRunAt(long nextRunAt) {
        this.nextRunAt = nextRunAt;
    }
}
