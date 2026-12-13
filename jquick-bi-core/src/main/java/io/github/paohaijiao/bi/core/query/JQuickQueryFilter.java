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
package io.github.paohaijiao.bi.core.query;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 逻辑查询筛选条件。IN / BETWEEN 操作符的 value 为集合或数组。
 *
 * <p>线程安全：构造完成后字段只读。</p>
 */
public class JQuickQueryFilter {

    private String field;

    private JQuickFilterOperator operator;

    private Object value;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickQueryFilter() {
    }

    /**
     * 构造筛选条件。
     *
     * @param field    字段名，不可为空
     * @param operator 操作符，不可为 null
     * @param value    条件值，IS_NULL / NOT_NULL 时可为空
     * @throws JQuickBIException 字段或操作符为空
     */
    public JQuickQueryFilter(String field, JQuickFilterOperator operator, Object value) {
        setField(field);
        if (operator == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "筛选操作符不能为 null");
        }
        this.operator = operator;
        this.value = value;
    }

    /**
     * 返回字段名。
     *
     * @return 字段名
     */
    public String getField() {
        return field;
    }

    /**
     * 设置字段名。
     *
     * @param field 字段名，不可为空
     */
    public void setField(String field) {
        if (field == null || field.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "筛选字段名不能为空");
        }
        this.field = field;
    }

    /**
     * 返回操作符。
     *
     * @return 操作符
     */
    public JQuickFilterOperator getOperator() {
        return operator;
    }

    /**
     * 设置操作符。
     *
     * @param operator 操作符，不可为 null
     */
    public void setOperator(JQuickFilterOperator operator) {
        if (operator == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "筛选操作符不能为 null");
        }
        this.operator = operator;
    }

    /**
     * 返回条件值。
     *
     * @return 条件值
     */
    public Object getValue() {
        return value;
    }

    /**
     * 设置条件值。
     *
     * @param value 条件值
     */
    public void setValue(Object value) {
        this.value = value;
    }
}
