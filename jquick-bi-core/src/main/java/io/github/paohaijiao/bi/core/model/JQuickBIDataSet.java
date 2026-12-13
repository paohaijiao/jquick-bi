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
package io.github.paohaijiao.bi.core.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.math.BigDecimal;
import java.util.*;

/**
 * 数据集：一张或多张数据表的容器。所有模块间的数据交付均使用该类型。
 *
 * <p>线程安全：{@link #immutableView()} 返回不可变视图，可跨线程安全读取。</p>
 */
public class JQuickBIDataSet {

    private String name;

    private List<JQuickBIDataTable> tables = new ArrayList<JQuickBIDataTable>();

    private Map<String, Object> metadata = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickBIDataSet() {
    }

    /**
     * 构造单表数据集。
     *
     * @param name  数据集名称，不可为空
     * @param table 数据表，不可为 null
     * @throws JQuickBIException 参数为空
     */
    public JQuickBIDataSet(String name, JQuickBIDataTable table) {
        this(name, Collections.singletonList(table));
    }

    /**
     * 构造多表数据集。
     *
     * @param name   数据集名称，不可为空
     * @param tables 数据表清单，不可为 null 且表名唯一
     * @throws JQuickBIException 参数非法或表名重复
     */
    public JQuickBIDataSet(String name, List<JQuickBIDataTable> tables) {
        setName(name);
        setTables(tables);
    }

    /**
     * 返回数据集名称。
     *
     * @return 数据集名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置数据集名称。
     *
     * @param name 数据集名称，不可为空
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集名称不能为空");
        }
        this.name = name;
    }

    /**
     * 返回数据表的不可变视图。
     *
     * @return 数据表清单
     */
    public List<JQuickBIDataTable> getTables() {
        return Collections.unmodifiableList(tables);
    }

    /**
     * 设置数据表。
     *
     * @param tables 数据表清单，不可为 null 且表名唯一
     * @throws JQuickBIException 数据表为空或表名重复
     */
    public void setTables(List<JQuickBIDataTable> tables) {
        if (tables == null || tables.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据表清单不能为空");
        }
        Set<String> names = new HashSet<String>();
        for (JQuickBIDataTable table : tables) {
            if (table == null || !names.add(table.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "数据表为空或表名重复");
            }
        }
        this.tables = new ArrayList<JQuickBIDataTable>(tables);
    }

    /**
     * 返回元数据的不可修改视图。
     *
     * @return 元数据
     */
    public Map<String, Object> getMetadata() {
        return Collections.unmodifiableMap(metadata);
    }

    /**
     * 设置元数据。
     *
     * @param metadata 元数据，不可为 null
     */
    public void setMetadata(Map<String, Object> metadata) {
        if (metadata == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集元数据不能为 null");
        }
        this.metadata = new LinkedHashMap<String, Object>(metadata);
    }

    /**
     * 返回数据表数量。
     *
     * @return 数据表数量
     */
    public int tableCount() {
        return tables.size();
    }

    /**
     * 按下标返回数据表。
     *
     * @param index 从 0 开始的下标
     * @return 数据表
     * @throws JQuickBIException 下标越界
     */
    public JQuickBIDataTable getTable(int index) {
        if (index < 0 || index >= tables.size()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数据表下标越界: " + index);
        }
        return tables.get(index);
    }

    /**
     * 按名称返回数据表。
     *
     * @param name 表名
     * @return 数据表
     * @throws JQuickBIException 表名不存在
     */
    public JQuickBIDataTable getTable(String name) {
        for (JQuickBIDataTable table : tables) {
            if (table.getName().equals(name)) {
                return table;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数据集不存在数据表: " + name);
    }

    /**
     * 返回首张数据表。
     *
     * @return 首张数据表
     */
    public JQuickBIDataTable firstTable() {
        return tables.get(0);
    }

    /**
     * 返回首张数据表的数据行。
     *
     * @return 数据行不可变视图
     */
    public List<JQuickBIRow> getRows() {
        return firstTable().getRows();
    }

    /**
     * 返回首张数据表的列定义。
     *
     * @return 列定义不可变视图
     */
    public List<JQuickBIColumn> getColumns() {
        return firstTable().getColumns();
    }

    /**
     * 追加数据表。
     *
     * @param table 数据表，不可为 null 且表名不重复
     * @throws JQuickBIException 参数非法或表名重复
     */
    public void addTable(JQuickBIDataTable table) {
        if (table == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据表不能为 null");
        }
        for (JQuickBIDataTable existing : tables) {
            if (existing.getName().equals(table.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "数据表名称重复: " + table.getName());
            }
        }
        tables.add(table);
    }

    /**
     * 把首张表转换为 javelin 数据集，复用其分组、排序与聚合能力。
     *
     * @return 转换后的数据集
     */
    public com.github.paohaijiao.statement.JQuickDataSet toStatementDataSet() {
        JQuickBIDataTable source = firstTable();
        List<com.github.paohaijiao.statement.JQuickColumnMeta> columns =
                new ArrayList<com.github.paohaijiao.statement.JQuickColumnMeta>();
        for (JQuickBIColumn column : source.getColumns()) {
            columns.add(new com.github.paohaijiao.statement.JQuickColumnMeta(
                    column.getName(), javaTypeOf(column.getDataType()), column.getLabel()));
        }
        List<com.github.paohaijiao.statement.JQuickRow> rows =
                new ArrayList<com.github.paohaijiao.statement.JQuickRow>();
        for (JQuickBIRow row : source.getRows()) {
            rows.add(new com.github.paohaijiao.statement.JQuickRow(row.toMap()));
        }
        return new com.github.paohaijiao.statement.JQuickDataSet(columns, rows);
    }

    private static Class<?> javaTypeOf(JQuickDataType type) {
        switch (type) {
            case STRING:
                return String.class;
            case INTEGER:
                return Integer.class;
            case LONG:
                return Long.class;
            case DECIMAL:
                return BigDecimal.class;
            case DOUBLE:
                return Double.class;
            case BOOLEAN:
                return Boolean.class;
            case DATE:
            case DATETIME:
            case TIME:
                return Date.class;
            default:
                return Object.class;
        }
    }

    /**
     * 返回不可变数据集视图。
     *
     * @return 不可变数据集
     */
    public JQuickBIDataSet immutableView() {
        JQuickBIDataSet view = new JQuickBIDataSet();
        view.name = name;
        List<JQuickBIDataTable> safeTables = new ArrayList<JQuickBIDataTable>(tables.size());
        for (JQuickBIDataTable table : tables) {
            safeTables.add(table.immutableView());
        }
        view.tables = Collections.unmodifiableList(safeTables);
        view.metadata = Collections.unmodifiableMap(new LinkedHashMap<String, Object>(metadata));
        return view;
    }

    @Override
    public String toString() {
        return "JQuickBIDataSet{name=" + name + ", tables=" + tables.size() + '}';
    }
}
