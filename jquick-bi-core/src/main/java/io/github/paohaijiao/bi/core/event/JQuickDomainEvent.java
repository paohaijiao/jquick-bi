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
package io.github.paohaijiao.bi.core.event;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 领域事件。用于画布变更审计、查询执行埋点与上层订阅。
 *
 * <p>线程安全：负载映射返回不可修改视图。</p>
 */
public class JQuickDomainEvent {

    private String id;

    private String eventType;

    private String source;

    private String principalId;

    private String traceId;

    private long timestamp;

    private Map<String, Object> payload = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickDomainEvent() {
    }

    /**
     * 返回事件标识。
     *
     * @return 事件标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置事件标识。
     *
     * @param id 事件标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回事件类型。
     *
     * @return 事件类型
     */
    public String getEventType() {
        return eventType;
    }

    /**
     * 设置事件类型。
     *
     * @param eventType 事件类型，不可为空
     */
    public void setEventType(String eventType) {
        if (eventType == null || eventType.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "事件类型不能为空");
        }
        this.eventType = eventType;
    }

    /**
     * 返回事件来源。
     *
     * @return 事件来源
     */
    public String getSource() {
        return source;
    }

    /**
     * 设置事件来源。
     *
     * @param source 事件来源
     */
    public void setSource(String source) {
        this.source = source;
    }

    /**
     * 返回触发主体标识。
     *
     * @return 触发主体标识
     */
    public String getPrincipalId() {
        return principalId;
    }

    /**
     * 设置触发主体标识。
     *
     * @param principalId 触发主体标识
     */
    public void setPrincipalId(String principalId) {
        this.principalId = principalId;
    }

    /**
     * 返回追踪标识。
     *
     * @return 追踪标识
     */
    public String getTraceId() {
        return traceId;
    }

    /**
     * 设置追踪标识。
     *
     * @param traceId 追踪标识
     */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /**
     * 返回事件发生时间。
     *
     * @return 时间戳，Epoch 毫秒
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * 设置事件发生时间。
     *
     * @param timestamp 时间戳
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * 返回事件负载的不可修改视图。
     *
     * @return 事件负载
     */
    public Map<String, Object> getPayload() {
        return Collections.unmodifiableMap(payload);
    }

    /**
     * 设置事件负载。
     *
     * @param payload 事件负载，不可为 null
     */
    public void setPayload(Map<String, Object> payload) {
        if (payload == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "事件负载不能为 null");
        }
        this.payload = new LinkedHashMap<String, Object>(payload);
    }
}
