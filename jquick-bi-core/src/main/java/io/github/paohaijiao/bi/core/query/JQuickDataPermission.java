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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 数据权限条件。由鉴权上下文产出，查询层统一合并；条件为空时按 fail-closed 拒绝返回全量数据。
 *
 * <p>线程安全：集合字段返回不可变视图。</p>
 */
public class JQuickDataPermission {

    private String dataSetDefinitionId;

    private String principalId;

    private List<JQuickQueryFilter> rowFilters = new ArrayList<JQuickQueryFilter>();

    private List<String> maskedColumns = new ArrayList<String>();

    private boolean failClosed = true;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickDataPermission() {
    }

    /**
     * 返回数据集定义标识。
     *
     * @return 数据集定义标识
     */
    public String getDataSetDefinitionId() {
        return dataSetDefinitionId;
    }

    /**
     * 设置数据集定义标识。
     *
     * @param dataSetDefinitionId 数据集定义标识，不可为空
     */
    public void setDataSetDefinitionId(String dataSetDefinitionId) {
        if (dataSetDefinitionId == null || dataSetDefinitionId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义标识不能为空");
        }
        this.dataSetDefinitionId = dataSetDefinitionId;
    }

    /**
     * 返回主体标识。
     *
     * @return 主体标识
     */
    public String getPrincipalId() {
        return principalId;
    }

    /**
     * 设置主体标识。
     *
     * @param principalId 主体标识
     */
    public void setPrincipalId(String principalId) {
        this.principalId = principalId;
    }

    /**
     * 返回行级筛选条件的不可变视图。
     *
     * @return 行级筛选条件
     */
    public List<JQuickQueryFilter> getRowFilters() {
        return Collections.unmodifiableList(rowFilters);
    }

    /**
     * 设置行级筛选条件。
     *
     * @param rowFilters 行级筛选条件，不可为 null
     */
    public void setRowFilters(List<JQuickQueryFilter> rowFilters) {
        if (rowFilters == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "行级筛选条件不能为 null");
        }
        this.rowFilters = new ArrayList<JQuickQueryFilter>(rowFilters);
    }

    /**
     * 返回列级脱敏字段名的不可变视图。
     *
     * @return 脱敏字段名清单
     */
    public List<String> getMaskedColumns() {
        return Collections.unmodifiableList(maskedColumns);
    }

    /**
     * 设置列级脱敏字段名清单。
     *
     * @param maskedColumns 脱敏字段名清单，不可为 null
     */
    public void setMaskedColumns(List<String> maskedColumns) {
        if (maskedColumns == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "脱敏字段清单不能为 null");
        }
        this.maskedColumns = new ArrayList<String>(maskedColumns);
    }

    /**
     * 返回条件缺失时是否拒绝查询。
     *
     * @return 拒绝返回 true
     */
    public boolean isFailClosed() {
        return failClosed;
    }

    /**
     * 设置条件缺失时的处理策略。
     *
     * @param failClosed 为 true 时条件缺失即拒绝查询
     */
    public void setFailClosed(boolean failClosed) {
        this.failClosed = failClosed;
    }

    /**
     * 判断是否不存在任何权限约束。
     *
     * @return 无条件返回 true
     */
    public boolean isEmpty() {
        return rowFilters.isEmpty() && maskedColumns.isEmpty();
    }
}
