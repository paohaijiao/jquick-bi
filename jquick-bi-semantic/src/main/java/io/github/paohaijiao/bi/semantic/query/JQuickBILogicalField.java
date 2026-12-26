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
package io.github.paohaijiao.bi.semantic.query;

import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import lombok.Data;

/**
 * 逻辑查询中的字段描述。不表达任何数据源语法。
 */
@Data
public class JQuickBILogicalField {

    private String name;

    private String label;

    private JQuickDataType dataType;

    private JQuickAggregationType aggregation;

    private String expressionSource;

    public JQuickBILogicalField() {
    }

    public JQuickBILogicalField(String name, String label, JQuickDataType dataType, JQuickAggregationType aggregation, String expressionSource) {
        this.name = name;
        this.label = label;
        this.dataType = dataType;
        this.aggregation = aggregation;
        this.expressionSource = expressionSource;
    }

}
