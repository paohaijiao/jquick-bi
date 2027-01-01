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
package io.github.paohaijiao.bi.query.adapter;

import com.github.paohaijiao.factory.JQuickConnectorFactory;
import com.github.paohaijiao.param.JContext;
import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.query.convert.JQuickBIResultConverter;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 默认连接器适配器，委托 jquick-connector 执行查询并完成结果转换。
 */
@Priority(100)
public class JQuickBIDefaultConnectorAdapter implements JQuickBIConnectorAdapter {

    private static final Pattern VARIABLE = Pattern.compile("\\{([A-Za-z_][A-Za-z0-9_.]*)\\}");

    @Override
    public String getId() {
        return "query.connector.default";
    }

    @Override
    public boolean supports(JQuickDataSourceConfig config) {
        if (config == null) {
            return false;
        }
        try {
            JQuickBIConnectorTypeResolver.resolve(config);
            return true;
        } catch (JQuickBIException error) {
            return false;
        }
    }

    @Override
    public JQuickBIDataSet execute(JQuickBIConnectorRequest request, JQuickBIContext context, Map<String, Object> variables) {
        if (request == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "连接器请求不能为 null");
        }
        JContext connectorContext = new JContext();
        if (variables != null) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                connectorContext.put(entry.getKey(), entry.getValue());
            }
        }
        String connectorQuery = materialize(request.getConnectorQuery(), variables);
        try {
            JQuickConnectorFactory factory = new JQuickConnectorFactory(connectorContext);
            com.github.paohaijiao.statement.JQuickDataSet raw = factory.executeQuery(connectorQuery);
            String name = request.getLogicalQuery().getDataSetDefinitionId();
            JQuickBIDataSet converted = JQuickBIResultConverter.convert(raw, name, request.getLogicalQuery().getFields(), request.getPermission().getMaskedColumns());
            return applyRowPermissions(converted, request.getPermission().getRowFilters(), variables);
        } catch (JQuickBIException error) {
            throw error;
        } catch (RuntimeException error) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "连接器查询执行失败: " + error.getClass().getName() + ", " + error.getMessage(), error);
        }
    }

    private static String materialize(String connectorQuery, Map<String, Object> variables) {
        if (connectorQuery == null) {
            return null;
        }
        Matcher matcher = VARIABLE.matcher(connectorQuery);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String name = matcher.group(1);
            Object value = variables == null ? null : variables.get(name);
            if (value == null) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "变量值缺失: " + name);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(literal(value)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String literal(Object value) {
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        String text = String.valueOf(value);
        return "'" + text.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    private static JQuickBIDataSet applyRowPermissions(JQuickBIDataSet dataSet, List<JQuickQueryFilter> filters, Map<String, Object> variables) {
        if (dataSet == null || filters == null || filters.isEmpty()) {
            return dataSet;
        }
        for (JQuickBIDataTable table : dataSet.getTables()) {
            List<JQuickBIRow> kept = new ArrayList<JQuickBIRow>();
            for (JQuickBIRow row : table.getRows()) {
                if (matches(row, filters, variables)) {
                    kept.add(row);
                }
            }
            table.setRows(kept);
        }
        return dataSet;
    }

    private static boolean matches(JQuickBIRow row, List<JQuickQueryFilter> filters, Map<String, Object> variables) {
        for (JQuickQueryFilter filter : filters) {
            Object expected = resolve(filter.getValue(), variables);
            Object actual = value(row, filter.getField());
            if (!matches(actual, expected, filter.getOperator())) {
                return false;
            }
        }
        return true;
    }

    private static Object resolve(Object value, Map<String, Object> variables) {
        if (!(value instanceof JQuickBIVariableRef)) {
            return value;
        }
        String name = ((JQuickBIVariableRef) value).getName();
        Object resolved = variables == null ? null : variables.get(name);
        if (resolved == null) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_PERMISSION_DENIED, "行级权限变量值缺失: " + name);
        }
        return resolved;
    }

    private static Object value(JQuickBIRow row, String field) {
        try {
            return row.get(field);
        } catch (RuntimeException ignored) {
            for (String name : row.getColumnNames()) {
                if (name.equalsIgnoreCase(field)) {
                    return row.get(name);
                }
            }
            return null;
        }
    }

    private static boolean matches(Object actual, Object expected, JQuickFilterOperator operator) {
        if (operator == JQuickFilterOperator.IS_NULL) {
            return actual == null;
        }
        if (operator == JQuickFilterOperator.NOT_NULL) {
            return actual != null;
        }
        if (actual == null) {
            return false;
        }
        if (operator == JQuickFilterOperator.LIKE) {
            return like(actual, expected);
        }
        if (operator == JQuickFilterOperator.IN || operator == JQuickFilterOperator.NOT_IN) {
            boolean found = contains(expected, actual);
            return operator == JQuickFilterOperator.IN ? found : !found;
        }
        if (operator == JQuickFilterOperator.BETWEEN) {
            List<Object> bounds = bounds(expected);
            return bounds.size() >= 2
                    && compare(actual, bounds.get(0)) >= 0
                    && compare(actual, bounds.get(1)) <= 0;
        }
        if (operator == null) {
            return false;
        }
        switch (operator) {
            case EQ:
                return equal(actual, expected);
            case NE:
                return !equal(actual, expected);
            case GT:
                return compare(actual, expected) > 0;
            case GE:
                return compare(actual, expected) >= 0;
            case LT:
                return compare(actual, expected) < 0;
            case LE:
                return compare(actual, expected) <= 0;
            default:
                return false;
        }
    }

    private static boolean equal(Object left, Object right) {
        if (left instanceof Number && right instanceof Number) {
            BigDecimal first = decimal(left);
            BigDecimal second = decimal(right);
            return first != null && second != null && first.compareTo(second) == 0;
        }
        return String.valueOf(left).equals(String.valueOf(right));
    }

    private static int compare(Object left, Object right) {
        if (left instanceof Number && right instanceof Number) {
            BigDecimal first = decimal(left);
            BigDecimal second = decimal(right);
            if (first != null && second != null) {
                return first.compareTo(second);
            }
        }
        return String.valueOf(left).compareTo(String.valueOf(right));
    }

    private static BigDecimal decimal(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (!(value instanceof Number)) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private static boolean contains(Object expected, Object actual) {
        if (expected instanceof Collection<?>) {
            for (Object item : (Collection<?>) expected) {
                if (equal(actual, item)) {
                    return true;
                }
            }
            return false;
        }
        if (expected != null && expected.getClass().isArray()) {
            int length = java.lang.reflect.Array.getLength(expected);
            for (int i = 0; i < length; i++) {
                if (equal(actual, java.lang.reflect.Array.get(expected, i))) {
                    return true;
                }
            }
            return false;
        }
        return equal(actual, expected);
    }

    private static List<Object> bounds(Object expected) {
        List<Object> result = new ArrayList<Object>();
        if (expected instanceof Collection<?>) {
            result.addAll((Collection<?>) expected);
        } else if (expected != null && expected.getClass().isArray()) {
            int length = java.lang.reflect.Array.getLength(expected);
            for (int i = 0; i < length; i++) {
                result.add(java.lang.reflect.Array.get(expected, i));
            }
        } else {
            result.add(expected);
        }
        return result;
    }

    private static boolean like(Object actual, Object expected) {
        String text = String.valueOf(actual);
        StringBuilder regex = new StringBuilder("^");
        String pattern = String.valueOf(expected);
        for (int i = 0; i < pattern.length(); i++) {
            char ch = pattern.charAt(i);
            if (ch == '%') {
                regex.append(".*");
            } else if (ch == '_') {
                regex.append('.');
            } else {
                regex.append(Pattern.quote(String.valueOf(ch)));
            }
        }
        regex.append('$');
        return Pattern.matches(regex.toString(), text);
    }

    @Override
    public JQuickBIDataSourceMetadata probe(JQuickDataSourceConfig config, JQuickBIContext context) {
        String connectorType = JQuickBIConnectorTypeResolver.resolve(config);
        JQuickBIDataSourceMetadata metadata = new JQuickBIDataSourceMetadata(config.getId(), connectorType, false, "未配置连接探查查询");
        Object probeQuery = config.getConnectionParams().get("probeQuery");
        if (probeQuery == null || String.valueOf(probeQuery).trim().isEmpty()) {
            return metadata;
        }
        try {
            JContext connectorContext = new JContext();
            JQuickConnectorFactory factory = new JQuickConnectorFactory(connectorContext);
            factory.executeQuery(String.valueOf(probeQuery));
            List<String> tables = new ArrayList<String>();
            Object configuredTables = config.getConnectionParams().get("tables");
            if (configuredTables instanceof List<?>) {
                for (Object table : (List<?>) configuredTables) {
                    tables.add(String.valueOf(table));
                }
            } else if (configuredTables != null) {
                String[] parts = String.valueOf(configuredTables).split(",");
                for (String part : parts) {
                    if (!part.trim().isEmpty()) {
                        tables.add(part.trim());
                    }
                }
            }
            JQuickBIDataSourceMetadata reachable = new JQuickBIDataSourceMetadata(config.getId(), connectorType, true, "探查成功");
            for (String table : tables) {
                reachable.addTable(table, new ArrayList<String>());
            }
            return reachable;
        } catch (RuntimeException error) {
            return new JQuickBIDataSourceMetadata(config.getId(), connectorType, false, "探查失败: " + error.getClass().getSimpleName());
        }
    }
}
