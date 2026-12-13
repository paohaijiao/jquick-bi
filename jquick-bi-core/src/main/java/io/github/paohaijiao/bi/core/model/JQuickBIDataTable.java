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

import java.util.*;

/**
 * 数据表：列定义与数据行的集合。构造与写入时校验列数、列名唯一性与行结构一致性。
 *
 * <p>线程安全：{@link #immutableView()} 返回不可变视图，供跨模块交付使用。</p>
 */
public class JQuickBIDataTable {

    private String name;

    private List<JQuickBIColumn> columns = new ArrayList<JQuickBIColumn>();

    private List<JQuickBIRow> rows = new ArrayList<JQuickBIRow>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickBIDataTable() {
    }

    /**
     * 构造数据表。
     *
     * @param name    表名称，不可为空
     * @param columns 列定义，不可为 null 且列名唯一
     * @param rows    数据行，不可为 null 且每行列数与列定义一致
     * @throws JQuickBIException 参数非法或结构不一致
     */
    public JQuickBIDataTable(String name, List<JQuickBIColumn> columns, List<JQuickBIRow> rows) {
        setName(name);
        setColumns(columns);
        if (rows == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据行清单不能为 null");
        }
        for (JQuickBIRow row : rows) {
            validateRow(row);
        }
        this.rows = new ArrayList<JQuickBIRow>(rows);
    }

    /**
     * 返回表名称。
     *
     * @return 表名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置表名称。
     *
     * @param name 表名称，不可为空
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据表名称不能为空");
        }
        this.name = name;
    }

    /**
     * 返回列定义的不可变视图。
     *
     * @return 列定义清单
     */
    public List<JQuickBIColumn> getColumns() {
        return Collections.unmodifiableList(columns);
    }

    /**
     * 设置列定义。
     *
     * @param columns 列定义，不可为 null 且列名唯一
     * @throws JQuickBIException 列定义为空或列名重复
     */
    public void setColumns(List<JQuickBIColumn> columns) {
        if (columns == null || columns.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "列定义不能为空");
        }
        Set<String> names = new HashSet<String>();
        for (JQuickBIColumn column : columns) {
            if (column == null || !names.add(column.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                        "列定义为空或列名重复: " + (column == null ? "null" : column.getName()));
            }
        }
        this.columns = new ArrayList<JQuickBIColumn>(columns);
    }

    /**
     * 返回数据行的不可变视图。
     *
     * @return 数据行清单
     */
    public List<JQuickBIRow> getRows() {
        return Collections.unmodifiableList(rows);
    }

    /**
     * 设置数据行。
     *
     * @param rows 数据行，不可为 null
     * @throws JQuickBIException 行结构与列定义不一致
     */
    public void setRows(List<JQuickBIRow> rows) {
        if (rows == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据行清单不能为 null");
        }
        for (JQuickBIRow row : rows) {
            validateRow(row);
        }
        this.rows = new ArrayList<JQuickBIRow>(rows);
    }

    /**
     * 返回列数。
     *
     * @return 列数
     */
    public int columnCount() {
        return columns.size();
    }

    /**
     * 返回行数。
     *
     * @return 行数
     */
    public int rowCount() {
        return rows.size();
    }

    /**
     * 按下标返回数据行。
     *
     * @param index 从 0 开始的行下标
     * @return 数据行
     * @throws JQuickBIException 下标越界
     */
    public JQuickBIRow getRow(int index) {
        if (index < 0 || index >= rows.size()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数据行下标越界: " + index);
        }
        return rows.get(index);
    }

    /**
     * 按列名返回列定义。
     *
     * @param name 列名
     * @return 列定义
     * @throws JQuickBIException 列名不存在
     */
    public JQuickBIColumn getColumn(String name) {
        for (JQuickBIColumn column : columns) {
            if (column.getName().equals(name)) {
                return column;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数据表中不存在列: " + name);
    }

    /**
     * 返回列名对应的下标。
     *
     * @param name 列名
     * @return 从 0 开始的列下标
     * @throws JQuickBIException 列名不存在
     */
    public int indexOfColumn(String name) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).getName().equals(name)) {
                return i;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数据表中不存在列: " + name);
    }

    /**
     * 追加数据行。
     *
     * @param row 数据行，不可为 null 且列数与列定义一致
     * @throws JQuickBIException 行结构不一致
     */
    public void addRow(JQuickBIRow row) {
        validateRow(row);
        rows.add(row);
    }

    /**
     * 返回不可变表视图。
     *
     * @return 不可变数据表
     */
    public JQuickBIDataTable immutableView() {
        JQuickBIDataTable view = new JQuickBIDataTable();
        view.name = name;
        List<JQuickBIColumn> safeColumns = new ArrayList<JQuickBIColumn>(columns);
        List<JQuickBIRow> safeRows = new ArrayList<JQuickBIRow>(rows.size());
        for (JQuickBIRow row : rows) {
            safeRows.add(row.immutableCopy());
        }
        view.columns = Collections.unmodifiableList(safeColumns);
        view.rows = Collections.unmodifiableList(safeRows);
        return view;
    }

    private void validateRow(JQuickBIRow row) {
        if (row == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据行不能为 null");
        }
        if (row.size() != columns.size()) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                    "数据行列数与列定义不一致: " + row.size() + " / " + columns.size());
        }
        for (int i = 0; i < columns.size(); i++) {
            if (!columns.get(i).getName().equals(row.getColumnNames().get(i))) {
                throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                        "数据行第 " + i + " 列名称与列定义不一致");
            }
        }
    }

    @Override
    public String toString() {
        return "JQuickBIDataTable{name=" + name + ", columns=" + columns.size() + ", rows=" + rows.size() + '}';
    }
}
