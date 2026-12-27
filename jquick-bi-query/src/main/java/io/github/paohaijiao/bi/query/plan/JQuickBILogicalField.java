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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.paohaijiao.bi.query.plan;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import lombok.Data;
/**
 * 逻辑查询中的字段映射。source 为数据源字段，name 为交付给上层的字段。
 */
@Data
public class JQuickBILogicalField {

    private String name;

    private String label;

    private String source;

    private String jsonPath;

    private JQuickDataType dataType;

    private JQuickAggregationType aggregation;

    private String expression;

    public JQuickBILogicalField() {
    }

    public JQuickBILogicalField(String name, String source, JQuickDataType dataType) {
        this(name, name, source, null, dataType, null, null);
    }

    public JQuickBILogicalField(String name, String label, String source, String jsonPath, JQuickDataType dataType, JQuickAggregationType aggregation, String expression) {
        setName(name);
        this.label = label;
        this.source = source;
        this.jsonPath = jsonPath;
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段类型不能为 null");
        }
        this.dataType = dataType;
        this.aggregation = aggregation;
        this.expression = expression;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段名不能为空");
        }
        this.name = name;
    }

    public void setDataType(JQuickDataType dataType) {
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段类型不能为 null");
        }
        this.dataType = dataType;
    }

    public boolean isJsonPath() {
        return jsonPath != null && !jsonPath.trim().isEmpty();
    }

    public String mappingSource() {
        return isJsonPath() ? jsonPath : source;
    }
}
