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
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalField;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 把连接器返回的数据集转换为 core 数据集，并在本模块内隔离外部库类型。
 */
public final class JQuickBIResultConverter {

    private static final String MASK = "****";

    private JQuickBIResultConverter() {
    }

    public static JQuickBIDataSet convert(com.github.paohaijiao.statement.JQuickDataSet source, String dataSetName, List<JQuickBILogicalField> expectedFields, Set<String> maskedColumns) {
        if (source == null) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "连接器返回数据集不能为 null");
        }
        List<JQuickBIColumn> columns = resolveColumns(source, expectedFields);
        List<String> names = new ArrayList<String>();
        for (JQuickBIColumn column : columns) {
            names.add(column.getName());
        }
        List<JQuickBIRow> rows = new ArrayList<JQuickBIRow>();
        List<com.github.paohaijiao.statement.JQuickRow> sourceRows = source.getRows();
        if (sourceRows != null) {
            for (com.github.paohaijiao.statement.JQuickRow sourceRow : sourceRows) {
                if (sourceRow == null) {
                    throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "连接器返回空数据行");
                }
                List<Object> values = new ArrayList<Object>(names.size());
                for (JQuickBIColumn column : columns) {
                    Object value = sourceRow.get(column.getName());
                    if (maskedColumns != null && maskedColumns.contains(column.getName())) {
                        value = MASK;
                    } else {
                        value = normalize(value, column.getDataType());
                    }
                    values.add(value);
                }
                if (values.size() != names.size()) {
                    throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "数据行列数与列定义不一致");
                }
                rows.add(new JQuickBIRow(new ArrayList<String>(names), values));
            }
        }
        JQuickBIDataTable table = new JQuickBIDataTable("result", columns, rows);
        JQuickBIDataSet dataSet = new JQuickBIDataSet(dataSetName, table);
        dataSet.setMetadata(Collections.<String, Object>singletonMap("converter", JQuickBIResultConverter.class.getSimpleName()));
        return dataSet;
    }

    private static List<JQuickBIColumn> resolveColumns(com.github.paohaijiao.statement.JQuickDataSet source, List<JQuickBILogicalField> expectedFields) {
        Map<String, JQuickBILogicalField> expected = new LinkedHashMap<String, JQuickBILogicalField>();
        if (expectedFields != null) {
            for (JQuickBILogicalField field : expectedFields) {
                expected.put(field.getName(), field);
            }
        }
        List<com.github.paohaijiao.statement.JQuickColumnMeta> sourceColumns = source.getColumns();
        List<JQuickBIColumn> columns = new ArrayList<JQuickBIColumn>();
        if (sourceColumns != null && !sourceColumns.isEmpty()) {
            for (int i = 0; i < sourceColumns.size(); i++) {
                com.github.paohaijiao.statement.JQuickColumnMeta meta = sourceColumns.get(i);
                JQuickBILogicalField field = expected.get(meta.getName());
                JQuickDataType dataType = field != null && field.getDataType() != null ? field.getDataType() : fromJavaType(meta.getType());
                String label = field != null && field.getLabel() != null ? field.getLabel() : meta.getSource();
                columns.add(new JQuickBIColumn(meta.getName(), label, dataType, true, i));
            }
            return columns;
        }
        if (expected.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "连接器结果与查询计划均未包含列定义");
        }
        int index = 0;
        for (JQuickBILogicalField field : expected.values()) {
            columns.add(new JQuickBIColumn(field.getName(), field.getLabel(), field.getDataType(), true, index++));
        }
        return columns;
    }

    private static JQuickDataType fromJavaType(Class<?> type) {
        if (type == null) {
            return JQuickDataType.OBJECT;
        }
        if (String.class.isAssignableFrom(type) || Character.class.isAssignableFrom(type)) {
            return JQuickDataType.STRING;
        }
        if (Integer.class.isAssignableFrom(type) || Short.class.isAssignableFrom(type)
                || Byte.class.isAssignableFrom(type) || int.class.equals(type)) {
            return JQuickDataType.INTEGER;
        }
        if (Long.class.isAssignableFrom(type)) {
            return JQuickDataType.LONG;
        }
        if (BigDecimal.class.isAssignableFrom(type)) {
            return JQuickDataType.DECIMAL;
        }
        if (Float.class.isAssignableFrom(type) || Double.class.isAssignableFrom(type)) {
            return JQuickDataType.DOUBLE;
        }
        if (Boolean.class.isAssignableFrom(type)) {
            return JQuickDataType.BOOLEAN;
        }
        if (Date.class.isAssignableFrom(type)) {
            return JQuickDataType.DATETIME;
        }
        return JQuickDataType.OBJECT;
    }

    private static Object normalize(Object value, JQuickDataType type) {
        if (value == null) {
            return null;
        }
        switch (type) {
            case INTEGER:
                return value instanceof Number ? Integer.valueOf(((Number) value).intValue()) : value;
            case LONG:
                return value instanceof Number ? Long.valueOf(((Number) value).longValue()) : value;
            case DECIMAL:
                if (value instanceof BigDecimal) {
                    return value;
                }
                return value instanceof Number
                        ? BigDecimal.valueOf(((Number) value).doubleValue()) : value;
            case BOOLEAN:
                if (value instanceof Boolean) {
                    return value;
                }
                return "true".equalsIgnoreCase(String.valueOf(value));
            default:
                return value;
        }
    }
}
