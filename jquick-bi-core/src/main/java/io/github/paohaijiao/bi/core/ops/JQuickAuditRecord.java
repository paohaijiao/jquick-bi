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
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 审计记录。仅保存必要字段，不保存授权凭证、密码与完整查询字符串。
 *
 * <p>线程安全：详情映射返回不可修改视图。</p>
 */
@Data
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
