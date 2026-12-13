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
 * 逻辑查询排序条件。
 *
 * <p>线程安全：构造完成后字段只读。</p>
 */
public class JQuickQuerySort {

    private String field;

    private boolean ascending = true;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickQuerySort() {
    }

    /**
     * 构造排序条件。
     *
     * @param field     字段名，不可为空
     * @param ascending 是否升序
     * @throws JQuickBIException field 为空
     */
    public JQuickQuerySort(String field, boolean ascending) {
        setField(field);
        this.ascending = ascending;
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
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "排序字段名不能为空");
        }
        this.field = field;
    }

    /**
     * 返回是否升序。
     *
     * @return 升序返回 true
     */
    public boolean isAscending() {
        return ascending;
    }

    /**
     * 设置是否升序。
     *
     * @param ascending 是否升序
     */
    public void setAscending(boolean ascending) {
        this.ascending = ascending;
    }
}
