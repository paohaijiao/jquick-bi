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

/**
 * 查询结果元信息。用于慢查询治理、缓存命中统计与审计。
 *
 * <p>线程安全：构造完成后字段只读。</p>
 */
public class JQuickQueryResultMeta {

    private String queryId;

    private long rowCount;

    private long elapsedMillis;

    private boolean cacheHit;

    private String dataSourceType;

    private long executeAt;


    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickQueryResultMeta() {
    }

    /**
     * 返回查询标识。
     *
     * @return 查询标识
     */
    public String getQueryId() {
        return queryId;
    }

    /**
     * 设置查询标识。
     *
     * @param queryId 查询标识
     */
    public void setQueryId(String queryId) {
        this.queryId = queryId;
    }

    /**
     * 返回返回行数。
     *
     * @return 行数
     */
    public long getRowCount() {
        return rowCount;
    }

    /**
     * 设置返回行数。
     *
     * @param rowCount 行数
     */
    public void setRowCount(long rowCount) {
        this.rowCount = rowCount;
    }

    /**
     * 返回执行耗时。
     *
     * @return 耗时，单位毫秒
     */
    public long getElapsedMillis() {
        return elapsedMillis;
    }

    /**
     * 设置执行耗时。
     *
     * @param elapsedMillis 耗时，单位毫秒
     */
    public void setElapsedMillis(long elapsedMillis) {
        this.elapsedMillis = elapsedMillis;
    }

    /**
     * 返回是否命中缓存。
     *
     * @return 命中返回 true
     */
    public boolean isCacheHit() {
        return cacheHit;
    }

    /**
     * 设置是否命中缓存。
     *
     * @param cacheHit 是否命中缓存
     */
    public void setCacheHit(boolean cacheHit) {
        this.cacheHit = cacheHit;
    }

    /**
     * 返回数据源类型。
     *
     * @return 数据源类型
     */
    public String getDataSourceType() {
        return dataSourceType;
    }

    /**
     * 设置数据源类型。
     *
     * @param dataSourceType 数据源类型
     */
    public void setDataSourceType(String dataSourceType) {
        this.dataSourceType = dataSourceType;
    }

    /**
     * 返回执行时间。
     *
     * @return 执行时间，Epoch 毫秒
     */
    public long getExecuteAt() {
        return executeAt;
    }

    /**
     * 设置执行时间。
     *
     * @param executeAt 执行时间，Epoch 毫秒
     */
    public void setExecuteAt(long executeAt) {
        this.executeAt = executeAt;
    }
}
