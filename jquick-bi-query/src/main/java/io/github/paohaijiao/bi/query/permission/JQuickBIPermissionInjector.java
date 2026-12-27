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
package io.github.paohaijiao.bi.query.permission;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * 在查询生成阶段合并数据权限。缺少有效行级条件时按 fail-closed 拒绝查询。
 */
public final class JQuickBIPermissionInjector {

    public static final String ATTRIBUTE_KEY = "bi.dataPermission";

    private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_.]*");

    public JQuickBIPermissionInjector() {
    }

    public JQuickBIPermissionPlan resolve(JQuickBILogicalQuery query, JQuickBIContext context, JQuickDataPermission provided) {
        JQuickDataPermission permission = provided;
        if (permission == null && context != null) {
            Object attribute = context.getAttribute(ATTRIBUTE_KEY);
            if (attribute instanceof JQuickDataPermission) {
                permission = (JQuickDataPermission) attribute;
            }
        }
        if (permission == null) {
            throw denied("缺少数据权限，拒绝返回全量数据");
        }
        if (query == null || query.getDataSetDefinitionId() == null) {
            throw denied("查询计划缺少数据集定义标识");
        }
        if (permission.getDataSetDefinitionId() != null
                && !permission.getDataSetDefinitionId().equals(query.getDataSetDefinitionId())) {
            throw denied("数据权限与查询数据集不匹配");
        }
        List<JQuickQueryFilter> rowFilters = validateRowFilters(permission.getRowFilters());
        if (rowFilters.isEmpty() && permission.isFailClosed()) {
            throw denied("数据权限未包含行级条件，拒绝返回全量数据");
        }
        Set<String> masked = validateColumns(permission.getMaskedColumns());
        Set<String> variables = new LinkedHashSet<String>();
        List<String> canonicalParts = new ArrayList<String>();
        for (JQuickQueryFilter filter : rowFilters) {
            Object value = filter.getValue();
            if (value instanceof JQuickBIVariableRef) {
                variables.add(((JQuickBIVariableRef) value).getName());
            }
            canonicalParts.add(filter.getField() + "|" + filter.getOperator() + "|" + render(value));
        }
        for (String column : new TreeSet<String>(masked)) {
            canonicalParts.add("mask:" + column);
        }
        Collections.sort(canonicalParts);
        return new JQuickBIPermissionPlan(rowFilters, masked, variables, join(canonicalParts, ";"));
    }

    private List<JQuickQueryFilter> validateRowFilters(List<JQuickQueryFilter> filters) {
        List<JQuickQueryFilter> safe = new ArrayList<JQuickQueryFilter>();
        try {
            for (JQuickQueryFilter filter : filters) {
                if (filter == null || filter.getField() == null
                        || !NAME.matcher(filter.getField()).matches()
                        || filter.getOperator() == null) {
                    throw denied("数据权限条件不合法");
                }
                safe.add(filter);
            }
        } catch (JQuickBIException error) {
            throw error;
        } catch (RuntimeException error) {
            throw denied("数据权限条件解析失败");
        }
        return safe;
    }

    private Set<String> validateColumns(List<String> columns) {
        Set<String> safe = new LinkedHashSet<String>();
        for (String column : columns) {
            if (column == null || !NAME.matcher(column).matches()) {
                throw denied("脱敏字段名不合法: " + column);
            }
            safe.add(column);
        }
        return safe;
    }

    private static String render(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof JQuickBIVariableRef) {
            return value.toString();
        }
        if (value instanceof Collection<?>) {
            List<String> parts = new ArrayList<String>();
            for (Object item : (Collection<?>) value) {
                parts.add(String.valueOf(item));
            }
            return "[" + join(parts, ",") + "]";
        }
        return String.valueOf(value);
    }

    private static String join(List<String> parts, String separator) {
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(separator);
            }
            builder.append(part);
        }
        return builder.toString();
    }

    private static JQuickBIException denied(String message) {
        return JQuickBIException.of(JQuickErrorCode.QUERY_PERMISSION_DENIED, message);
    }
}
