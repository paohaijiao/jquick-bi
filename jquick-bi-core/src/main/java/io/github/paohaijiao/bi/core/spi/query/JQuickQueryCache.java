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
package io.github.paohaijiao.bi.core.spi.query;

import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;

/**
 * 查询结果缓存 SPI。缓存键必须包含数据源、查询、变量、权限条件与租户维度。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickQueryCache {

    /**
     * 返回缓存实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 读取缓存。
     *
     * @param key 缓存键
     * @return 缓存数据集，未命中返回 null
     */
    JQuickBIDataSet get(String key);

    /**
     * 写入缓存。
     *
     * @param key       缓存键，不可为空
     * @param dataSet   数据集，不可为 null
     * @param ttlMillis 有效期，单位毫秒；小于等于 0 表示不设过期
     */
    void put(String key, JQuickBIDataSet dataSet, long ttlMillis);

    /**
     * 按键失效缓存。
     *
     * @param key 缓存键
     */
    void invalidate(String key);

    /**
     * 按数据源失效缓存。
     *
     * @param dataSourceId 数据源标识
     */
    void invalidateByDataSource(String dataSourceId);

    /**
     * 按租户失效缓存。
     *
     * @param tenantId 租户标识
     */
    void invalidateByTenant(String tenantId);

    /**
     * 清空缓存。
     */
    void clear();
}
