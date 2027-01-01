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
package io.github.paohaijiao.bi.integration.app;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.semantic.JQuickAggregationType;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalField;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.model.JQuickBICalculation;
import io.github.paohaijiao.bi.semantic.model.JQuickBIDimension;
import io.github.paohaijiao.bi.semantic.model.JQuickBIHierarchy;
import io.github.paohaijiao.bi.semantic.model.JQuickBIMetric;
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;
import io.github.paohaijiao.bi.semantic.query.JQuickBILogicalQueryConverter;
import io.github.paohaijiao.bi.visual.model.JQuickBIChartBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.Data;
/**
 * 集成示例使用的模型构造入口。只组装公开模型，不持有服务状态。
 */
public final class JQuickBIIntegrationFixtures {

    public static final String CANVAS_ID = "sales-dashboard";

    public static final String DATA_SET_DEFINITION_ID = "sales";

    public static final String DATA_SOURCE_ID = "h2-sales";

    private JQuickBIIntegrationFixtures() {
    }

    /**
     * 构造含维度、度量、计算字段与层级的语义定义。
     *
     * @return 语义数据集定义
     */
    public static JQuickBIDataSetDefinition definition() {
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition(DATA_SET_DEFINITION_ID, "销售数据集", DATA_SOURCE_ID, "table");
        definition.addField(new JQuickFieldMeta("region", "地区", JQuickDataType.STRING, false));
        definition.addField(new JQuickFieldMeta("province", "省份", JQuickDataType.STRING, true));
        definition.addField(new JQuickFieldMeta("city", "城市", JQuickDataType.STRING, true));
        definition.addField(new JQuickFieldMeta("amount", "金额", JQuickDataType.DECIMAL, true));
        definition.addDimension(new JQuickBIDimension("region", "地区", JQuickDataType.STRING));
        definition.addDimension(new JQuickBIDimension("province", "省份", JQuickDataType.STRING));
        definition.addDimension(new JQuickBIDimension("city", "城市", JQuickDataType.STRING));
        definition.addMetric(new JQuickBIMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00"));
        definition.addMetric(new JQuickBIMetric("total", "总额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", new JQuickBISemanticExpression("${amount} * 2")));
        definition.addCalculation(new JQuickBICalculation("doubleAmount", new JQuickBISemanticExpression("${amount} * 2"), Arrays.asList("amount")));
        definition.addHierarchy(new JQuickBIHierarchy("regionPath", Arrays.asList("region", "province", "city")));
        definition.addDefaultFilter(new JQuickQueryFilter("region", JQuickFilterOperator.NE, ""));
        return definition;
    }

    /**
     * 生成语义逻辑查询描述。
     *
     * @return 逻辑查询描述
     */
    public static io.github.paohaijiao.bi.semantic.query.JQuickBILogicalQuery semanticQuery() {
        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .id("sales-query")
                .dataSetDefinitionId(DATA_SET_DEFINITION_ID)
                .dimension("region")
                .metric("amount")
                .sort(new io.github.paohaijiao.bi.core.query.JQuickQuerySort("region", true))
                .build();
        return JQuickBILogicalQueryConverter.convert(definition(), request);
    }

    /**
     * 把语义逻辑查询映射为查询层计划。
     *
     * @param connectorProperties 连接器连接属性
     * @return 查询层计划
     */
    public static JQuickBILogicalQuery queryPlan(Map<String, Object> connectorProperties) {
        io.github.paohaijiao.bi.semantic.query.JQuickBILogicalQuery semantic = semanticQuery();
        JQuickBILogicalQuery plan = new JQuickBILogicalQuery();
        plan.setRequestId(semantic.getRequestId());
        plan.setDataSetDefinitionId(semantic.getDataSetDefinitionId());
        plan.setDataSourceId(DATA_SOURCE_ID);
        plan.setConnectorType("H2");
        plan.setPageNo(semantic.getPageNo());
        plan.setPageSize(semantic.getPageSize());
        plan.setTimeoutMillis(semantic.getTimeoutMillis());
        for (io.github.paohaijiao.bi.semantic.query.JQuickBILogicalField field : semantic.getDimensions()) {
            plan.addField(new JQuickBILogicalField(field.getName(), field.getLabel(), field.getName().toUpperCase(Locale.ROOT), null, field.getDataType(), null, null));
        }
        for (io.github.paohaijiao.bi.semantic.query.JQuickBILogicalField field : semantic.getMetrics()) {
            plan.addField(new JQuickBILogicalField(field.getName(), field.getLabel(), field.getName().toUpperCase(Locale.ROOT), null, JQuickDataType.DECIMAL, field.getAggregation(), field.getExpressionSource()));
        }
        for (JQuickQueryFilter filter : semantic.getFilters()) {
            plan.addFilter(filter);
        }
        for (io.github.paohaijiao.bi.core.query.JQuickQuerySort sort : semantic.getSorts()) {
            plan.addSort(sort);
        }
        for (Map.Entry<String, Object> entry : connectorProperties.entrySet()) {
            plan.addConnectorProperty(entry.getKey(), entry.getValue());
        }
        plan.allowVariable("biPassword");
        plan.setVariable("biPassword", "bipass");
        return plan;
    }

    /**
     * 从外部配置构造 H2 数据源配置。凭据以变量引用保存。
     *
     * @param section datasource 分区
     * @return 数据源配置
     */
    public static JQuickDataSourceConfig dataSource(Map<String, Object> section) {
        JQuickDataSourceConfig config = new JQuickDataSourceConfig();
        config.setId(text(section, "id", DATA_SOURCE_ID));
        config.setName(text(section, "name", "H2 示例数据源"));
        config.setType(JQuickDataSourceType.DATABASE);
        config.setSubType(text(section, "subType", "H2"));
        config.setCacheEnabled(bool(section, "cacheEnabled", true));
        config.setCredentialRef("biPassword");
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("driver", text(section, "driver", "org.h2.Driver"));
        params.put("url", text(section, "url", "jdbc:h2:mem:jquick_bi_example;DB_CLOSE_DELAY=-1"));
        params.put("username", text(section, "username", "biuser"));
        params.put("password", new JQuickBIVariableRef("biPassword"));
        params.put("sql", text(section, "sql", "SELECT REGION, AMOUNT FROM SALES"));
        params.put("cacheTtlMillis", longValue(section, "cacheTtlMillis", 60000L));
        Object probeQuery = section.get("probeQuery");
        if (probeQuery != null && !String.valueOf(probeQuery).trim().isEmpty()) {
            params.put("probeQuery", String.valueOf(probeQuery));
        }
        config.setConnectionParams(params);
        return config;
    }

    /**
     * 从数据源配置提取连接器属性。
     *
     * @param config 数据源配置
     * @return 连接器属性
     */
    public static Map<String, Object> connectorProperties(JQuickDataSourceConfig config) {
        Map<String, Object> result = new LinkedHashMap<String, Object>(config.getConnectionParams());
        result.remove("cacheTtlMillis");
        result.remove("probeQuery");
        return result;
    }

    /**
     * 构造含图表、表格、文本与联动规则的已发布画布。
     *
     * @return 画布
     */
    public static JQuickBICanvas canvas() {
        JQuickBICanvas canvas = new JQuickBICanvas(CANVAS_ID, "销售看板", 1024, 768, "#ffffff", "light", JQuickLayoutType.ABSOLUTE);
        canvas.setAuthor("integration");
        canvas.setMetadata(CollectionsSingletonMap());

        JQuickBICanvasElement chart = new JQuickBICanvasElement("chart-1", JQuickElementType.CHART, 20, 20, 600, 340, 1);
        chart.setBinding(new JQuickBIBinding(DATA_SET_DEFINITION_ID, "amount"));
        chart.setProperty("title", "地区金额");
        chart.setProperty("chartType", "BAR");
        chart.getStyle().set("backgroundColor", "#ffffff");

        JQuickBICanvasElement table = new JQuickBICanvasElement("table-1", JQuickElementType.TABLE, 640, 20, 360, 340, 2);
        table.setBinding(new JQuickBIBinding(DATA_SET_DEFINITION_ID, "region"));
        table.setProperty("title", "销售明细");

        JQuickBICanvasElement text = new JQuickBICanvasElement("text-1", JQuickElementType.TEXT, 20, 380, 980, 60, 3);
        text.setProperty("text", "集成示例看板");

        canvas.addElement(chart);
        canvas.addElement(table);
        canvas.addElement(text);
        canvas.addInteractionRule(new JQuickBIInteractionRule("rule-1", "chart-1", "table-1", io.github.paohaijiao.bi.core.interact.JQuickInteractionType.FILTER));
        canvas.publish(System.currentTimeMillis());
        return canvas;
    }

    /**
     * 构造示例数据集。
     *
     * @return 核心数据集
     */
    public static io.github.paohaijiao.bi.core.model.JQuickBIDataSet dataSet() {
        List<JQuickBIColumn> columns = Arrays.asList(new JQuickBIColumn("region", "地区", JQuickDataType.STRING, true, 0), new JQuickBIColumn("amount", "金额", JQuickDataType.DECIMAL, true, 1));
        List<io.github.paohaijiao.bi.core.model.JQuickBIRow> rows = Arrays.asList(
                new io.github.paohaijiao.bi.core.model.JQuickBIRow(Arrays.asList("region", "amount"), Arrays.<Object>asList("EAST", new BigDecimal("12.50"))),
                new io.github.paohaijiao.bi.core.model.JQuickBIRow(Arrays.asList("region", "amount"), Arrays.<Object>asList("WEST", new BigDecimal("8.00"))));
        return new io.github.paohaijiao.bi.core.model.JQuickBIDataSet(DATA_SET_DEFINITION_ID, new JQuickBIDataTable("result", columns, rows));
    }

    /**
     * 构造示例图表。
     *
     * @return 图表模型
     */
    public static JQuickChart chart() {
        return JQuickBIChartBuilder.chart()
                .id("chart-1")
                .title("地区金额")
                .type(io.github.paohaijiao.bi.core.chart.JQuickChartType.BAR)
                .size(600, 340)
                .theme("light")
                .series(JQuickBIChartBuilder.series(
                        "金额", "bar", "region", "#2f7ed8", new ArrayList<Object>(Arrays.<Object>asList(
                                new BigDecimal("12.50"), new BigDecimal("8.00")))))
                .build();
    }

    /**
     * 构造示例数据权限。不同租户使用不同的地区条件。
     *
     * @param principal 授权主体，可为 null
     * @param tenantId  租户标识，可为 null
     * @return 数据权限
     */
    public static JQuickDataPermission dataPermission(io.github.paohaijiao.bi.core.auth.JQuickPrincipal principal,
                                                      String tenantId) {
        JQuickDataPermission permission = new JQuickDataPermission();
        permission.setDataSetDefinitionId(DATA_SET_DEFINITION_ID);
        permission.setPrincipalId(principal == null ? "anonymous" : principal.getId());
        String region = "t-east".equalsIgnoreCase(tenantId) || tenantId == null || tenantId.trim().isEmpty()
                ? "EAST" : "WEST";
        permission.setRowFilters(Arrays.asList(new JQuickQueryFilter(
                "region", JQuickFilterOperator.EQ, region)));
        permission.setMaskedColumns(Arrays.asList("amount"));
        permission.setFailClosed(true);
        return permission;
    }

    /**
     * 构造示例登录请求文档。
     */
    @Data
    public static final class LoginRequest {
        private String username;
        private String credential;

    }

    private static Map<String, Object> CollectionsSingletonMap() {
        Map<String, Object> metadata = new LinkedHashMap<String, Object>();
        metadata.put("source", "jquick-bi-integration");
        return metadata;
    }

    private static String text(Map<String, Object> section, String key, String fallback) {
        Object value = section == null ? null : section.get(key);
        return value == null || String.valueOf(value).trim().isEmpty() ? fallback : String.valueOf(value).trim();
    }

    private static boolean bool(Map<String, Object> section, String key, boolean fallback) {
        Object value = section == null ? null : section.get(key);
        return value == null ? fallback : Boolean.parseBoolean(String.valueOf(value));
    }

    private static long longValue(Map<String, Object> section, String key, long fallback) {
        Object value = section == null ? null : section.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value == null) {
            return fallback;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
