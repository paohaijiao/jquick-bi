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

import io.github.paohaijiao.bi.core.model.JQuickDataType;

import java.util.Map;

/**
 * 语义维度。
 *
 * <p>线程安全：实现需保证读取方法返回不可变视图。</p>
 */
public interface JQuickDimension {

    /**
     * 返回维度字段名。
     *
     * @return 字段名
     */
    String getName();

    /**
     * 返回维度显示名。
     *
     * @return 显示名
     */
    String getLabel();

    /**
     * 返回维度数据类型。
     *
     * @return 数据类型
     */
    JQuickDataType getDataType();

    /**
     * 返回是否为时间维度。
     *
     * @return 时间维度返回 true
     */
    boolean isTimeDimension();

    /**
     * 返回值格式化规则。
     *
     * @return 格式化规则
     */
    String getFormat();

    /**
     * 返回枚举值到显示名的映射。
     *
     * @return 只读映射，非枚举维度返回空映射
     */
    Map<String, String> getEnumValues();

    /**
     * 返回时间粒度，非时间维度返回 null。
     *
     * @return 时间粒度
     */
    JQuickTimeGranularity getTimeGranularity();
}
