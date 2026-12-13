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

/**
 * 查询结果列定义。列序号决定其在行数据中的下标位置。
 *
 * <p>线程安全：构造完成后字段只读；由 {@link JQuickBIDataTable} 持有不可变视图。</p>
 */
public class JQuickBIColumn {

    private String name;

    private String label;

    private JQuickDataType dataType;

    private boolean nullable;

    private int ordinal;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickBIColumn() {
    }

    /**
     * 构造列定义。
     *
     * @param name     列标识，不可为空
     * @param label    展示名称
     * @param dataType 数据类型，不可为 null
     * @param nullable 是否允许空值
     * @param ordinal  列下标，从 0 开始
     */
    public JQuickBIColumn(String name, String label, JQuickDataType dataType, boolean nullable, int ordinal) {
        setName(name);
        this.label = label;
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "列数据类型不能为 null");
        }
        this.dataType = dataType;
        this.nullable = nullable;
        if (ordinal < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "列下标不能为负数: " + ordinal);
        }
        this.ordinal = ordinal;
    }

    /**
     * 返回列标识。
     *
     * @return 列标识
     */
    public String getName() {
        return name;
    }

    /**
     * 设置列标识。
     *
     * @param name 列标识，不可为空
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "列标识不能为空");
        }
        this.name = name;
    }

    /**
     * 返回展示名称。
     *
     * @return 展示名称
     */
    public String getLabel() {
        return label;
    }

    /**
     * 设置展示名称。
     *
     * @param label 展示名称
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * 返回数据类型。
     *
     * @return 数据类型
     */
    public JQuickDataType getDataType() {
        return dataType;
    }

    /**
     * 设置数据类型。
     *
     * @param dataType 数据类型，不可为 null
     */
    public void setDataType(JQuickDataType dataType) {
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "列数据类型不能为 null");
        }
        this.dataType = dataType;
    }

    /**
     * 返回是否允许空值。
     *
     * @return 允许空值返回 true
     */
    public boolean isNullable() {
        return nullable;
    }

    /**
     * 设置是否允许空值。
     *
     * @param nullable 是否允许空值
     */
    public void setNullable(boolean nullable) {
        this.nullable = nullable;
    }

    /**
     * 返回列下标。
     *
     * @return 列下标，从 0 开始
     */
    public int getOrdinal() {
        return ordinal;
    }

    /**
     * 设置列下标。
     *
     * @param ordinal 列下标，不可为负数
     */
    public void setOrdinal(int ordinal) {
        if (ordinal < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "列下标不能为负数: " + ordinal);
        }
        this.ordinal = ordinal;
    }
}
