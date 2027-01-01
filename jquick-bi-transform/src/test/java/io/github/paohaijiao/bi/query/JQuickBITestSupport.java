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
package io.github.paohaijiao.bi.query;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalField;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 查询模块测试辅助。
 */
public final class JQuickBITestSupport {

    public static final String DATA_SET_ID = "sales";

    private JQuickBITestSupport() {
    }

    public static JQuickBIContext context(String tenantId) {
        return JQuickBIContext.builder()
                .tenantId(tenantId)
                .userId("user-1")
                .credential("credential-ref")
                .timeoutMillis(30000L)
                .build();
    }

    public static JQuickDataSourceConfig config(String id, JQuickDataSourceType type,
                                                String subType, boolean cacheEnabled) {
        JQuickDataSourceConfig config = new JQuickDataSourceConfig();
        config.setId(id);
        config.setName(id);
        config.setType(type);
        config.setSubType(subType);
        config.setCacheEnabled(cacheEnabled);
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("host", "localhost");
        params.put("credential", "{credential}");
        params.put("cacheTtlMillis", 60000L);
        config.setConnectionParams(params);
        return config;
    }

    public static JQuickBILogicalQuery plan() {
        JQuickBILogicalQuery plan = new JQuickBILogicalQuery();
        plan.setDataSetDefinitionId(DATA_SET_ID);
        plan.setDataSourceId("ds-1");
        plan.setConnectorType("MYSQL");
        plan.addField(new JQuickBILogicalField("region", "地区", "region", null,
                JQuickDataType.STRING, null, null));
        plan.addField(new JQuickBILogicalField("amount", "金额", "amount", null,
                JQuickDataType.DECIMAL, null, null));
        plan.addConnectorProperty("host", "localhost");
        plan.addConnectorProperty("database", "bi");
        plan.addConnectorProperty("credential", new JQuickBIVariableRef("credential"));
        return plan;
    }

    public static JQuickQueryRequest request() {
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .id("query-1")
                .dataSetDefinitionId(DATA_SET_ID)
                .dimension("region")
                .metric("amount")
                .build();
        Map<String, Object> variables = new LinkedHashMap<String, Object>();
        variables.put("status", "ACTIVE");
        request.setVariables(variables);
        return request;
    }

    public static JQuickDataPermission permission() {
        JQuickDataPermission permission = new JQuickDataPermission();
        permission.setDataSetDefinitionId(DATA_SET_ID);
        permission.setPrincipalId("user-1");
        permission.setRowFilters(Arrays.asList(new JQuickQueryFilter(
                "tenantId", JQuickFilterOperator.EQ, new JQuickBIVariableRef("tenantId"))));
        permission.setMaskedColumns(Arrays.asList("amount"));
        return permission;
    }

    public static JQuickBIDataSet biDataSet(String name) {
        List<JQuickBIColumn> columns = Arrays.asList(
                new JQuickBIColumn("region", "地区", JQuickDataType.STRING, true, 0),
                new JQuickBIColumn("amount", "金额", JQuickDataType.DECIMAL, true, 1));
        List<JQuickBIRow> rows = Arrays.asList(
                new JQuickBIRow(Arrays.asList("region", "amount"),
                        Arrays.<Object>asList("EAST", new BigDecimal("12.50"))),
                new JQuickBIRow(Arrays.asList("region", "amount"),
                        Arrays.<Object>asList("WEST", new BigDecimal("8.00"))));
        return new JQuickBIDataSet(name, new JQuickBIDataTable("result", columns, rows));
    }

    public static com.github.paohaijiao.statement.JQuickDataSet statementDataSet() {
        List<com.github.paohaijiao.statement.JQuickColumnMeta> columns = new ArrayList<com.github.paohaijiao.statement.JQuickColumnMeta>();
        columns.add(new com.github.paohaijiao.statement.JQuickColumnMeta(
                "region", String.class, "地区"));
        columns.add(new com.github.paohaijiao.statement.JQuickColumnMeta(
                "amount", BigDecimal.class, "金额"));
        List<com.github.paohaijiao.statement.JQuickRow> rows = new ArrayList<com.github.paohaijiao.statement.JQuickRow>();
        Map<String, Object> first = new LinkedHashMap<String, Object>();
        first.put("region", "EAST");
        first.put("amount", new BigDecimal("12.50"));
        Map<String, Object> second = new LinkedHashMap<String, Object>();
        second.put("region", "WEST");
        second.put("amount", new BigDecimal("8.00"));
        rows.add(new com.github.paohaijiao.statement.JQuickRow(first));
        rows.add(new com.github.paohaijiao.statement.JQuickRow(second));
        return new com.github.paohaijiao.statement.JQuickDataSet(columns, rows);
    }
}
