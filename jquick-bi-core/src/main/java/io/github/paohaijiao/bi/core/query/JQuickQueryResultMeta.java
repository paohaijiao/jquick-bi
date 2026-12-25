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

import lombok.Data;

/**
 * 查询结果元信息。用于慢查询治理、缓存命中统计与审计。
 *
 * <p>线程安全：构造完成后字段只读。</p>
 */
@Data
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

}
