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
package io.github.paohaijiao.bi.core.semantic;

import io.github.paohaijiao.bi.core.expr.JQuickExpression;

/**
 * 语义度量。
 *
 * <p>线程安全：实现需保证读取方法不修改内部状态。</p>
 */
public interface JQuickMetric {

    /**
     * 返回度量字段名。
     *
     * @return 字段名
     */
    String getName();

    /**
     * 返回度量显示名。
     *
     * @return 显示名
     */
    String getLabel();

    /**
     * 返回聚合方式。
     *
     * @return 聚合方式
     */
    JQuickAggregationType getAggregation();

    /**
     * 返回数值精度。
     *
     * @return 小数位数
     */
    int getPrecision();

    /**
     * 返回计量单位。
     *
     * @return 单位
     */
    String getUnit();

    /**
     * 返回默认显示格式。
     *
     * @return 显示格式
     */
    String getFormat();

    /**
     * 返回派生指标表达式，基础指标返回 null。
     *
     * @return 派生表达式
     */
    JQuickExpression getExpression();
}
