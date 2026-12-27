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
package io.github.paohaijiao.bi.query.exec;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.query.convert.JQuickBIConnectorQueryBuilder;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionPlan;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 从上下文与请求中提取白名单变量，并校验查询中的占位符。
 */
public final class JQuickBIVariableBinder {

    private static final Set<String> RESERVED = new HashSet<String>(Arrays.asList("tenantId", "userId", "userName", "locale", "timeZone", "traceId", "credential"));

    private JQuickBIVariableBinder() {
    }

    public static Map<String, Object> bind(JQuickBILogicalQuery plan, JQuickBIContext context, JQuickBIPermissionPlan permission) {
        if (plan == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询计划与上下文不能为空");
        }
        Map<String, Object> values = new LinkedHashMap<String, Object>();
        values.put("tenantId", context.getTenantId());
        values.put("userId", context.getUserId());
        values.put("userName", context.getUserName());
        values.put("locale", context.getLocale());
        values.put("timeZone", context.getTimeZone());
        values.put("traceId", context.getTraceId());
        values.put("credential", context.getCredential());
        for (String name : plan.getAllowedVariables()) {
            if (RESERVED.contains(name)) {
                continue;
            }
            if (plan.getVariables().containsKey(name)) {
                values.put(name, plan.getVariables().get(name));
            } else if (context.getVariables().containsKey(name)) {
                values.put(name, context.getVariables().get(name));
            }
        }
        if (permission != null) {
            for (String name : permission.getReferencedVariables()) {
                if (plan.getVariables().containsKey(name)) {
                    values.put(name, plan.getVariables().get(name));
                } else if (context.getVariables().containsKey(name)) {
                    values.put(name, context.getVariables().get(name));
                }
            }
        }
        return values;
    }

    public static void validate(String connectorQuery, Map<String, Object> values) {
        List<String> names = JQuickBIConnectorQueryBuilder.placeholders(connectorQuery);
        for (String name : names) {
            if (!values.containsKey(name)) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "变量未在白名单中声明: " + name);
            }
            Object value = values.get(name);
            if (value == null) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "变量值缺失: " + name);
            }
            if (value instanceof String) {
                String text = (String) value;
                if (text.indexOf('{') >= 0 || text.indexOf('}') >= 0
                        || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
                    throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "变量值包含非法字符: " + name);
                }
            }
        }
    }
}
