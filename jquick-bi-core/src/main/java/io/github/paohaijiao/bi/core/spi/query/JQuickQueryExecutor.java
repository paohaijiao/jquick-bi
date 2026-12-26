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

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;

/**
 * 查询执行 SPI。
 *
 * <p>线程安全：实现需无状态或线程安全，供服务端并发调用。</p>
 */
public interface JQuickQueryExecutor {

    /**
     * 返回执行器标识。
     *
     * @return 执行器标识
     */
    String getId();

    /**
     * 判断是否支持该数据源配置。
     *
     * @param config 数据源配置
     * @return 支持返回 true
     */
    boolean supports(JQuickDataSourceConfig config);

    /**
     * 执行查询。数据权限由实现按上下文合并，调用方不拼接查询条件。
     *
     * @param request 查询请求，不可为 null
     * @param context BI 上下文，不可为 null
     * @return 查询结果
     * @throws JQuickBIException 请求或上下文为空、查询超时、权限不足
     */
    JQuickBIDataSet execute(JQuickQueryRequest request, JQuickBIContext context);
}
