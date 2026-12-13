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

import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;

import java.util.List;
import java.util.Map;

/**
 * 数据集定义。
 *
 * <p>线程安全：实现需保证读取方法返回不可变视图。</p>
 */
public interface JQuickDataSetDefinition {

    /**
     * 返回数据集定义标识。
     *
     * @return 数据集定义标识
     */
    String getId();

    /**
     * 返回数据集名称。
     *
     * @return 数据集名称
     */
    String getName();

    /**
     * 返回数据源配置引用标识。
     *
     * @return 数据源配置引用标识
     */
    String getDataSourceRef();

    /**
     * 返回来源类型，例如 table、view、query、rest、file。
     *
     * @return 来源类型
     */
    String getSourceType();

    /**
     * 返回字段清单。
     *
     * @return 字段不可变清单
     */
    List<JQuickFieldMeta> getFields();

    /**
     * 返回维度清单。
     *
     * @return 维度不可变清单
     */
    List<JQuickDimension> getDimensions();

    /**
     * 返回度量清单。
     *
     * @return 度量不可变清单
     */
    List<JQuickMetric> getMetrics();

    /**
     * 返回计算字段清单。
     *
     * @return 计算字段不可变清单
     */
    List<JQuickCalculation> getCalculations();

    /**
     * 返回层级清单。
     *
     * @return 层级不可变清单
     */
    List<JQuickHierarchy> getHierarchies();

    /**
     * 返回默认筛选条件。
     *
     * @return 默认筛选条件不可变清单
     */
    List<JQuickQueryFilter> getDefaultFilters();

    /**
     * 返回定义版本。
     *
     * @return 版本号
     */
    long getVersion();

    /**
     * 返回定义描述。
     *
     * @return 描述
     */
    String getDescription();

    /**
     * 返回标签映射。
     *
     * @return 只读标签映射
     */
    Map<String, String> getTags();
}
