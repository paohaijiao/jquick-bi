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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.paohaijiao.bi.query.adapter;

import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionPlan;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import lombok.Data;

/**
 * 交给连接器适配器的执行请求。外部库类型不会出现在该对象中。
 */
@Data
public class JQuickBIConnectorRequest {

    private final JQuickDataSourceConfig dataSourceConfig;

    private final JQuickBILogicalQuery logicalQuery;

    private final JQuickBIPermissionPlan permission;

    private final String connectorQuery;

    private final long timeoutMillis;

    public JQuickBIConnectorRequest(JQuickDataSourceConfig dataSourceConfig, JQuickBILogicalQuery logicalQuery, JQuickBIPermissionPlan permission, String connectorQuery, long timeoutMillis) {
        this.dataSourceConfig = dataSourceConfig;
        this.logicalQuery = logicalQuery;
        this.permission = permission;
        this.connectorQuery = connectorQuery;
        this.timeoutMillis = timeoutMillis;
    }

}
