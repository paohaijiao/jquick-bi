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
package io.github.paohaijiao.bi.store.auth;

import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 角色对单个数据集的数据权限规则。条件由查询层合并，本类不生成 SQL。
 */
@Data
public class JQuickBIDataRule {

    private String dataSetDefinitionId;

    private List<JQuickQueryFilter> rowFilters = new ArrayList<JQuickQueryFilter>();

    private List<String> maskedColumns = new ArrayList<String>();

    private boolean failClosed = true;

    /**
     * 供序列化框架使用。
     */
    public JQuickBIDataRule() {
    }

    /**
     * 构造数据权限规则
     */
    public JQuickBIDataRule(String dataSetDefinitionId) {
        this.dataSetDefinitionId = dataSetDefinitionId;
    }

    /**
     * 添加等值行筛选条件
     */
    public JQuickBIDataRule equal(String field, Object value) {
        rowFilters.add(new JQuickQueryFilter(field, JQuickFilterOperator.EQ, value));
        return this;
    }

    /**
     * 添加脱敏字段
     */
    public JQuickBIDataRule mask(String column) {
        maskedColumns.add(column);
        return this;
    }

    /**
     * 返回行筛选条件
     */
    public List<JQuickQueryFilter> getRowFilters() {
        return Collections.unmodifiableList(rowFilters);
    }

    /**
     * 设置行筛选条件
     */
    public void setRowFilters(List<JQuickQueryFilter> rowFilters) {
        this.rowFilters = rowFilters == null ? new ArrayList<JQuickQueryFilter>() : new ArrayList<JQuickQueryFilter>(rowFilters);
    }

    /**
     * 返回脱敏字段
     */
    public List<String> getMaskedColumns() {
        return Collections.unmodifiableList(maskedColumns);
    }

    /**
     * 设置脱敏字段
     */
    public void setMaskedColumns(List<String> maskedColumns) {
        this.maskedColumns = maskedColumns == null ? new ArrayList<String>() : new ArrayList<String>(maskedColumns);
    }

}
