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

package io.github.paohaijiao.bi.core.semantic;

import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.query.JQuickFilterOperator;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SemanticPackageTest {

    /**
     * 校验聚合方式枚举覆盖 BI 全部 6 种聚合语义，且每个常量可按名称往返解析。
     *
     * <pre>
     * SELECT SUM(amount), COUNT(*), AVG(amount), MAX(amount), MIN(amount),
     *        COUNT(DISTINCT customer_id)
     * FROM sales;
     * </pre>
     */
    @Test
    void aggregationTypeCoversFullBiAggregationVocabulary() {
        assertArrayEquals(new JQuickAggregationType[]{
                JQuickAggregationType.SUM,
                JQuickAggregationType.COUNT,
                JQuickAggregationType.AVG,
                JQuickAggregationType.MAX,
                JQuickAggregationType.MIN,
                JQuickAggregationType.DISTINCT_COUNT
        }, JQuickAggregationType.values());
        assertEquals(6, JQuickAggregationType.values().length);
        for (JQuickAggregationType type : JQuickAggregationType.values()) {
            assertEquals(type, JQuickAggregationType.valueOf(type.name()));
        }
    }

    /**
     * 校验时间粒度枚举按由粗到细排列（年→季→月→周→日→时），
     * 该顺序即下钻路径的生成依据，同时验证 valueOf 往返。
     *
     * <pre>
     * SELECT YEAR(order_date), QUARTER(order_date), MONTH(order_date),
     *        WEEK(order_date), DAY(order_date), HOUR(order_date)
     * FROM orders
     * GROUP BY YEAR(order_date), QUARTER(order_date), MONTH(order_date);
     * </pre>
     */
    @Test
    void timeGranularityIsOrderedFromCoarseToFineForDrillDown() {
        assertArrayEquals(new JQuickTimeGranularity[]{
                JQuickTimeGranularity.YEAR,
                JQuickTimeGranularity.QUARTER,
                JQuickTimeGranularity.MONTH,
                JQuickTimeGranularity.WEEK,
                JQuickTimeGranularity.DAY,
                JQuickTimeGranularity.HOUR
        }, JQuickTimeGranularity.values());
        assertEquals(0, JQuickTimeGranularity.YEAR.ordinal());
        assertEquals(1, JQuickTimeGranularity.QUARTER.ordinal());
        assertEquals(2, JQuickTimeGranularity.MONTH.ordinal());
        assertEquals(3, JQuickTimeGranularity.WEEK.ordinal());
        assertEquals(4, JQuickTimeGranularity.DAY.ordinal());
        assertEquals(5, JQuickTimeGranularity.HOUR.ordinal());
        for (JQuickTimeGranularity granularity : JQuickTimeGranularity.values()) {
            assertEquals(granularity, JQuickTimeGranularity.valueOf(granularity.name()));
        }
    }

    /**
     * 校验未定义的聚合方式或时间粒度名称会抛 IllegalArgumentException，避免静默忽略非法配置。
     * <pre>
     * SELECT MEDIAN(amount) FROM sales;        -- 无 MEDIAN 聚合，拒绝
     * SELECT * FROM orders GROUP BY MINUTE(order_date); -- 无 MINUTE 粒度，拒绝
     * </pre>
     */
    @Test
    void unknownAggregationOrGranularityNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> JQuickAggregationType.valueOf("MEDIAN"));
        assertThrows(IllegalArgumentException.class,
                () -> JQuickTimeGranularity.valueOf("MINUTE"));
    }

    /**
     * 校验 JQuickDimension 的全部读取方法：分别以枚举维度（带枚举值映射）
     * 和时间维度（带格式化规则与时间粒度）两种形态覆盖 name、label、dataType、
     * timeDimension、format、enumValues、timeGranularity。
     * <pre>
     * SELECT region,                              -- 枚举维度：EC -> 华东
     *        DATE_FORMAT(order_date, '%Y-%m-%d')  -- 时间维度：DAY 粒度、格式化
     * FROM sales
     * GROUP BY region, order_date;
     * </pre>
     */
    @Test
    void dimensionContractExposesAllAttributes() {
        Map<String, String> enumValues = new LinkedHashMap<String, String>();
        enumValues.put("EC", "华东");
        JQuickDimension enumDimension = new StubDimension("region", "地区", JQuickDataType.STRING, false, null, enumValues, null);
        assertEquals("region", enumDimension.getName());
        assertEquals("地区", enumDimension.getLabel());
        assertEquals(JQuickDataType.STRING, enumDimension.getDataType());
        assertFalse(enumDimension.isTimeDimension());
        assertEquals(Collections.singletonMap("EC", "华东"), enumDimension.getEnumValues());
        JQuickDimension timeDimension = new StubDimension("order_date", "订单日期", JQuickDataType.DATE, true, "yyyy-MM-dd", Collections.<String, String>emptyMap(), JQuickTimeGranularity.DAY);
        assertTrue(timeDimension.isTimeDimension());
        assertEquals("yyyy-MM-dd", timeDimension.getFormat());
        assertEquals(JQuickTimeGranularity.DAY, timeDimension.getTimeGranularity());
        assertTrue(timeDimension.getEnumValues().isEmpty());
    }

    /**
     * 校验 JQuickMetric 的全部读取方法：基础指标（无表达式）与派生指标（带表达式）
     * 两种形态覆盖 name、label、aggregation、precision、unit、format、expression，
     * 并验证派生表达式源文本与解析状态。
     * <pre>
     * SELECT SUM(amount) AS "金额",              -- SUM、精度 2、单位 CNY
     *        AVG(amount) * 0.06 AS "税额"        -- 派生表达式 ${amount} * 0.06
     * FROM sales;
     * </pre>
     */
    @Test
    void metricContractExposesAggregationPrecisionAndDerivedExpression() {
        JQuickMetric base = new StubMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", null);
        assertEquals("amount", base.getName());
        assertEquals("金额", base.getLabel());
        assertEquals(JQuickAggregationType.SUM, base.getAggregation());
        assertEquals(2, base.getPrecision());
        assertEquals("CNY", base.getUnit());
        assertEquals("#,##0.00", base.getFormat());
        assertEquals(null, base.getExpression());
        JQuickExpression derivedExpression = new StubExpression("${amount} * 0.06");
        JQuickMetric derived = new StubMetric("tax", "税额", JQuickAggregationType.AVG, 4, "CNY", "#,##0.0000", derivedExpression);
        assertEquals(JQuickAggregationType.AVG, derived.getAggregation());
        assertEquals(4, derived.getPrecision());
        assertSame(derivedExpression, derived.getExpression());
        assertEquals("${amount} * 0.06", derived.getExpression().getSource());
        assertTrue(derived.getExpression().isParsed());
    }

    /**
     * 校验 JQuickCalculation 的计算表达式与依赖字段清单读取一致，
     * 覆盖 name、expression、dependencies 三个方法。
     * <pre>
     * SELECT amount * rate AS tax   -- 依赖 amount、rate；表达式 ${amount} * ${rate}
     * FROM sales;
     * </pre>
     */
    @Test
    void calculationContractExposesExpressionAndDependencies() {
        JQuickExpression expression = new StubExpression("${amount} * ${rate}");
        JQuickCalculation calculation = new StubCalculation("tax", expression, Arrays.asList("amount", "rate"));
        assertEquals("tax", calculation.getName());
        assertSame(expression, calculation.getExpression());
        assertEquals(Arrays.asList("amount", "rate"), calculation.getDependencies());
    }

    /**
     * 校验 JQuickHierarchy 保留由粗到细的层级下钻维度路径，覆盖 name、dimensionNames。
     * <pre>
     * SELECT province, city, district, SUM(amount)
     * FROM sales
     * GROUP BY province, city, district;
     * </pre>
     */
    @Test
    void hierarchyContractExposesOrderedDimensionNames() {
        JQuickHierarchy hierarchy = new StubHierarchy(
                "region-path", Arrays.asList("province", "city", "district"));
        assertEquals("region-path", hierarchy.getName());
        assertEquals(Arrays.asList("province", "city", "district"), hierarchy.getDimensionNames());
    }

    /**
     * 校验 JQuickDataSetDefinition 完整聚合数据集口径的全部组成：
     * 基础标识（id、name、dataSourceRef、sourceType、version、description、tags）
     * 与语义部件（fields、dimensions、metrics、calculations、hierarchies、defaultFilters）。
     * <pre>
     * SELECT region AS "地区",                       -- 维度
     *        SUM(amount) AS "金额",                  -- 度量
     *        SUM(amount) * 0.06 AS "税额"            -- 计算字段
     * FROM sales                                    -- dataSourceRef=ds-ref, sourceType=table
     * WHERE region = '华东'                          -- defaultFilters
     * GROUP BY region                               -- 层级 geo: province → city
     * ORDER BY "金额" DESC;                          -- version=3, tags{owner=bi-team}
     * </pre>
     */
    @Test
    void dataSetDefinitionContractAggregatesAllSemanticParts() {
        JQuickDimension dimension = new StubDimension("region", "地区", JQuickDataType.STRING, false, null, Collections.<String, String>emptyMap(), null);
        JQuickMetric metric = new StubMetric("amount", "金额", JQuickAggregationType.SUM, 2, "CNY", "#,##0.00", null);
        JQuickCalculation calculation = new StubCalculation("tax", new StubExpression("${amount} * 0.06"), Collections.singletonList("amount"));
        JQuickHierarchy hierarchy = new StubHierarchy("geo", Arrays.asList("province", "city"));
        JQuickFieldMeta field = new JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true);
        JQuickQueryFilter filter = new JQuickQueryFilter("region", JQuickFilterOperator.EQ, "华东");
        Map<String, String> tags = new LinkedHashMap<String, String>();
        tags.put("owner", "bi-team");
        JQuickDataSetDefinition definition = new StubDataSetDefinition(
                "ds-1", "销售数据集", "ds-ref", "table",
                Collections.singletonList(field),
                Collections.singletonList(dimension),
                Collections.singletonList(metric),
                Collections.singletonList(calculation),
                Collections.singletonList(hierarchy),
                Collections.singletonList(filter),
                3L, "销售口径", tags);

        assertEquals("ds-1", definition.getId());
        assertEquals("销售数据集", definition.getName());
        assertEquals("ds-ref", definition.getDataSourceRef());
        assertEquals("table", definition.getSourceType());
        assertEquals(Collections.singletonList(field), definition.getFields());
        assertEquals(Collections.singletonList(dimension), definition.getDimensions());
        assertEquals(Collections.singletonList(metric), definition.getMetrics());
        assertEquals(Collections.singletonList(calculation), definition.getCalculations());
        assertEquals(Collections.singletonList(hierarchy), definition.getHierarchies());
        assertEquals(Collections.singletonList(filter), definition.getDefaultFilters());
        assertEquals(3L, definition.getVersion());
        assertEquals("销售口径", definition.getDescription());
        assertEquals(Collections.singletonMap("owner", "bi-team"), definition.getTags());
    }

    /**
     * 源文本表达式桩，用于验证接口持有表达式的场景。
     */
    private static final class StubExpression implements JQuickExpression {
        private final String source;

        private StubExpression(String source) {
            this.source = source;
        }

        @Override
        public String getSource() {
            return source;
        }
    }

    /**
     * 维度桩，承载枚举维度与时间维度所需的全部属性。
     */
    private static final class StubDimension implements JQuickDimension {

        private final String name;

        private final String label;

        private final JQuickDataType dataType;

        private final boolean timeDimension;

        private final String format;

        private final Map<String, String> enumValues;

        private final JQuickTimeGranularity timeGranularity;

        private StubDimension(String name, String label, JQuickDataType dataType, boolean timeDimension, String format, Map<String, String> enumValues, JQuickTimeGranularity timeGranularity) {
            this.name = name;
            this.label = label;
            this.dataType = dataType;
            this.timeDimension = timeDimension;
            this.format = format;
            this.enumValues = enumValues;
            this.timeGranularity = timeGranularity;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public JQuickDataType getDataType() {
            return dataType;
        }

        @Override
        public boolean isTimeDimension() {
            return timeDimension;
        }

        @Override
        public String getFormat() {
            return format;
        }

        @Override
        public Map<String, String> getEnumValues() {
            return enumValues;
        }

        @Override
        public JQuickTimeGranularity getTimeGranularity() {
            return timeGranularity;
        }
    }

    /**
     * 度量桩，区分基础指标与带派生表达式的指标。
     */
    private static final class StubMetric implements JQuickMetric {
        private final String name;
        private final String label;
        private final JQuickAggregationType aggregation;
        private final int precision;
        private final String unit;
        private final String format;
        private final JQuickExpression expression;

        private StubMetric(String name, String label, JQuickAggregationType aggregation,
                           int precision, String unit, String format, JQuickExpression expression) {
            this.name = name;
            this.label = label;
            this.aggregation = aggregation;
            this.precision = precision;
            this.unit = unit;
            this.format = format;
            this.expression = expression;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public JQuickAggregationType getAggregation() {
            return aggregation;
        }

        @Override
        public int getPrecision() {
            return precision;
        }

        @Override
        public String getUnit() {
            return unit;
        }

        @Override
        public String getFormat() {
            return format;
        }

        @Override
        public JQuickExpression getExpression() {
            return expression;
        }
    }

    /**
     * 计算字段桩，保存表达式与依赖字段清单。
     */
    private static final class StubCalculation implements JQuickCalculation {
        private final String name;
        private final JQuickExpression expression;
        private final List<String> dependencies;

        private StubCalculation(String name, JQuickExpression expression, List<String> dependencies) {
            this.name = name;
            this.expression = expression;
            this.dependencies = dependencies;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public JQuickExpression getExpression() {
            return expression;
        }

        @Override
        public List<String> getDependencies() {
            return dependencies;
        }
    }

    /**
     * 层级桩，保存由粗到细的下钻维度路径。
     */
    private static final class StubHierarchy implements JQuickHierarchy {
        private final String name;
        private final List<String> dimensionNames;

        private StubHierarchy(String name, List<String> dimensionNames) {
            this.name = name;
            this.dimensionNames = dimensionNames;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public List<String> getDimensionNames() {
            return dimensionNames;
        }
    }

    /**
     * 数据集定义桩，聚合字段、维度、度量、计算字段、层级与默认筛选等全部语义部件。
     */
    private static final class StubDataSetDefinition implements JQuickDataSetDefinition {
        private final String id;
        private final String name;
        private final String dataSourceRef;
        private final String sourceType;
        private final List<JQuickFieldMeta> fields;
        private final List<JQuickDimension> dimensions;
        private final List<JQuickMetric> metrics;
        private final List<JQuickCalculation> calculations;
        private final List<JQuickHierarchy> hierarchies;
        private final List<JQuickQueryFilter> defaultFilters;
        private final long version;
        private final String description;
        private final Map<String, String> tags;

        private StubDataSetDefinition(String id, String name, String dataSourceRef, String sourceType,
                                      List<JQuickFieldMeta> fields, List<JQuickDimension> dimensions,
                                      List<JQuickMetric> metrics, List<JQuickCalculation> calculations,
                                      List<JQuickHierarchy> hierarchies,
                                      List<JQuickQueryFilter> defaultFilters,
                                      long version, String description, Map<String, String> tags) {
            this.id = id;
            this.name = name;
            this.dataSourceRef = dataSourceRef;
            this.sourceType = sourceType;
            this.fields = fields;
            this.dimensions = dimensions;
            this.metrics = metrics;
            this.calculations = calculations;
            this.hierarchies = hierarchies;
            this.defaultFilters = defaultFilters;
            this.version = version;
            this.description = description;
            this.tags = tags;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getDataSourceRef() {
            return dataSourceRef;
        }

        @Override
        public String getSourceType() {
            return sourceType;
        }

        @Override
        public List<JQuickFieldMeta> getFields() {
            return fields;
        }

        @Override
        public List<JQuickDimension> getDimensions() {
            return dimensions;
        }

        @Override
        public List<JQuickMetric> getMetrics() {
            return metrics;
        }

        @Override
        public List<JQuickCalculation> getCalculations() {
            return calculations;
        }

        @Override
        public List<JQuickHierarchy> getHierarchies() {
            return hierarchies;
        }

        @Override
        public List<JQuickQueryFilter> getDefaultFilters() {
            return defaultFilters;
        }

        @Override
        public long getVersion() {
            return version;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public Map<String, String> getTags() {
            return tags;
        }
    }
}
