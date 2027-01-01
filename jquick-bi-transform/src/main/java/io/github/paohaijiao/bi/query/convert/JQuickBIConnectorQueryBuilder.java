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
package io.github.paohaijiao.bi.query.convert;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQuerySort;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionPlan;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalField;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 把逻辑查询转换为 jquick-connector 可执行的类 SQL 查询。
 */
public final class JQuickBIConnectorQueryBuilder {

    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([A-Za-z_][A-Za-z0-9_.]*)\\}");

    private JQuickBIConnectorQueryBuilder() {
    }

    public static String build(JQuickBILogicalQuery query, JQuickBIPermissionPlan permission) {
        if (query == null || query.getFields().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "查询计划缺少字段映射");
        }
        if (permission == null) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_PERMISSION_DENIED, "查询缺少生效的数据权限");
        }
        StringBuilder sql = new StringBuilder("SELECT ");
        boolean first = true;
        for (JQuickBILogicalField field : query.getFields()) {
            if (!first) {
                sql.append(", ");
            }
            first = false;
            sql.append(field.isJsonPath()
                    ? "path(" + quote(field.getJsonPath()) + ")"
                    : "field(" + identifier(field.mappingSource(), "源字段") + ")");
            sql.append(" -> ").append(identifier(field.getName(), "目标字段"));
            sql.append(':').append(dataTypeToken(field.getDataType()));
        }
        String connectorType = query.getConnectorType();
        if (connectorType == null || !IDENTIFIER.matcher(connectorType).matches()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                    "连接器类型不合法: " + connectorType);
        }
        sql.append(" FROM ").append(connectorType).append('(');
        List<String> properties = new ArrayList<String>();
        for (Map.Entry<String, Object> entry : query.getConnectorProperties().entrySet()) {
            properties.add(entry.getKey() + ": " + value(entry.getValue()));
        }
        for (int i = 0; i < permission.getRowFilters().size(); i++) {
            JQuickQueryFilter filter = permission.getRowFilters().get(i);
            String expression = filter.getField() + " " + filter.getOperator() + " "
                    + value(filter.getValue());
            properties.add("permissionRow" + i + ": " + quote(expression));
        }
        for (int i = 0; i < permission.getMaskedColumns().size(); i++) {
            String column = new ArrayList<String>(permission.getMaskedColumns()).get(i);
            properties.add("maskedColumn" + i + ": " + quote(column));
        }
        for (JQuickQuerySort sort : query.getSorts()) {
            properties.add("orderBy: " + quote(sort.getField()
                    + (sort.isAscending() ? " ASC" : " DESC")));
        }
        properties.add("pageNo: " + query.getPageNo());
        properties.add("pageSize: " + query.getPageSize());
        sql.append(join(properties, ", ")).append(')');
        return sql.toString();
    }

    public static List<String> placeholders(String connectorQuery) {
        List<String> names = new ArrayList<String>();
        if (connectorQuery == null) {
            return names;
        }
        Matcher matcher = PLACEHOLDER.matcher(connectorQuery);
        while (matcher.find()) {
            String name = matcher.group(1);
            if (!names.contains(name)) {
                names.add(name);
            }
        }
        return names;
    }

    private static String value(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof JQuickBIVariableRef) {
            return value.toString();
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Collection<?>) {
            List<String> parts = new ArrayList<String>();
            for (Object item : (Collection<?>) value) {
                parts.add(String.valueOf(item));
            }
            return quote(join(parts, ","));
        }
        return quote(String.valueOf(value));
    }

    private static String quote(String text) {
        if (text == null || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "查询文本包含非法换行");
        }
        return "'" + text.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    private static String identifier(String name, String label) {
        if (name == null || !IDENTIFIER.matcher(name).matches()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, label + "不合法: " + name);
        }
        return name;
    }

    private static String dataTypeToken(JQuickDataType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段类型不能为 null");
        }
        switch (type) {
            case DECIMAL:
            case DOUBLE:
                return "double";
            case DATETIME:
            case TIME:
                return "date";
            default:
                return type.getTypeName();
        }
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
}
