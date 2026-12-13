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
 * 审计记录。仅保存必要字段，不保存授权凭证、密码与完整查询字符串。
 *
 * <p>线程安全：详情映射返回不可修改视图。</p>
 */
public class JQuickAuditRecord {

    private String id;

    private String principal;

    private String action;

    private String object;

    private String result;

    private long timestamp;

    private String traceId;

    private Map<String, Object> detail = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickAuditRecord() {
    }

    /**
     * 返回审计记录标识。
     *
     * @return 记录标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置审计记录标识。
     *
     * @param id 记录标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回操作主体。
     *
     * @return 操作主体
     */
    public String getPrincipal() {
        return principal;
    }

    /**
     * 设置操作主体。
     *
     * @param principal 操作主体
     */
    public void setPrincipal(String principal) {
        this.principal = principal;
    }

    /**
     * 返回操作动作。
     *
     * @return 操作动作
     */
    public String getAction() {
        return action;
    }

    /**
     * 设置操作动作。
     *
     * @param action 操作动作，不可为空
     */
    public void setAction(String action) {
        if (action == null || action.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "审计动作不能为空");
        }
        this.action = action;
    }

    /**
     * 返回操作对象。
     *
     * @return 操作对象
     */
    public String getObject() {
        return object;
    }

    /**
     * 设置操作对象。
     *
     * @param object 操作对象
     */
    public void setObject(String object) {
        this.object = object;
    }

    /**
     * 返回操作结果。
     *
     * @return 操作结果
     */
    public String getResult() {
        return result;
    }

    /**
     * 设置操作结果。
     *
     * @param result 操作结果
     */
    public void setResult(String result) {
        this.result = result;
    }

    /**
     * 返回操作时间。
     *
     * @return 操作时间，Epoch 毫秒
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * 设置操作时间。
     *
     * @param timestamp 操作时间
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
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
     * 返回审计详情的不可修改视图。
     *
     * @return 审计详情
     */
    public Map<String, Object> getDetail() {
        return Collections.unmodifiableMap(detail);
    }

    /**
     * 设置审计详情。
     *
     * @param detail 审计详情，不可为 null
     */
    public void setDetail(Map<String, Object> detail) {
        if (detail == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "审计详情不能为 null");
        }
        this.detail = new LinkedHashMap<String, Object>(detail);
    }
}
