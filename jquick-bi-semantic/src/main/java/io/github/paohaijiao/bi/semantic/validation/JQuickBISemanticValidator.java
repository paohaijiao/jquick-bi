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
package io.github.paohaijiao.bi.semantic.validation;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.semantic.*;
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 语义模型校验。校验失败以语义类错误码快速返回。
 */
public final class JQuickBISemanticValidator {

    private static final Pattern REFERENCE = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_.]*)\\}");

    private JQuickBISemanticValidator() {
    }

    /**
     * 校验数据集定义内部引用、命名冲突与循环依赖。
     */
    public static void validate(JQuickDataSetDefinition definition) {
        if (definition == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义不能为 null");
        }
        requireText(definition.getId(), "数据集定义标识");
        requireText(definition.getName(), "数据集定义名称");
        requireText(definition.getDataSourceRef(), "数据源引用");
        requireText(definition.getSourceType(), "来源类型");
        Set<String> fieldNames = new LinkedHashSet<String>();
        for (JQuickFieldMeta field : definition.getFields()) {
            if (field == null || !notBlank(field.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "字段标识不能为空");
            }
            if (!fieldNames.add(field.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "字段标识重复: " + field.getName());
            }
        }
        Map<String, String> owners = new HashMap<String, String>();
        Set<String> dimensionNames = new LinkedHashSet<String>();
        for (JQuickDimension dimension : definition.getDimensions()) {
            if (dimension == null || !notBlank(dimension.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "维度标识不能为空");
            }
            if (!fieldNames.contains(dimension.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "维度引用字段不存在: " + dimension.getName());
            }
            if (dimension.isTimeDimension() && dimension.getTimeGranularity() == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "时间维度必须声明时间粒度: " + dimension.getName());
            }
            if (!dimensionNames.add(dimension.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "维度标识重复: " + dimension.getName());
            }
            registerOwner(owners, dimension.getName(), "维度");
        }
        Set<String> metricNames = new LinkedHashSet<String>();
        for (JQuickMetric metric : definition.getMetrics()) {
            if (metric == null || !notBlank(metric.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "度量标识不能为空");
            }
            if (!metricNames.add(metric.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "度量标识重复: " + metric.getName());
            }
            registerOwner(owners, metric.getName(), "度量");
            if (!isDerived(metric) && !fieldNames.contains(metric.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "度量引用字段不存在: " + metric.getName());
            }
        }
        Map<String, List<String>> metricGraph = new HashMap<String, List<String>>();
        for (JQuickMetric metric : definition.getMetrics()) {
            if (isDerived(metric)) {
                List<String> dependencies = new ArrayList<String>();
                for (String reference : references(metric.getExpression())) {
                    if (!metricNames.contains(reference) && !fieldNames.contains(reference)) {
                        throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "派生指标引用不存在: " + reference);
                    }
                    if (metricNames.contains(reference)) {
                        dependencies.add(reference);
                    }
                }
                metricGraph.put(metric.getName(), dependencies);
            }
        }
        detectCycle(metricGraph, "派生指标");
        Set<String> calculationNames = new LinkedHashSet<String>();
        for (JQuickCalculation calculation : definition.getCalculations()) {
            if (calculation == null || !notBlank(calculation.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "计算字段标识不能为空");
            }
            if (!calculationNames.add(calculation.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "计算字段标识重复: " + calculation.getName());
            }
            registerOwner(owners, calculation.getName(), "计算字段");
            if (calculation.getExpression() == null || !notBlank(calculation.getExpression().getSource())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "计算字段表达式不能为空: " + calculation.getName());
            }
        }
        Map<String, List<String>> calculationGraph = new HashMap<String, List<String>>();
        for (JQuickCalculation calculation : definition.getCalculations()) {
            List<String> dependencies = calculation.getDependencies();
            if (dependencies == null || dependencies.isEmpty()) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "计算字段依赖不能为空: " + calculation.getName());
            }
            for (String dependency : dependencies) {
                if (!fieldNames.contains(dependency) && !metricNames.contains(dependency) && !calculationNames.contains(dependency)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "计算字段依赖不存在: " + dependency);
                }
            }
            for (String reference : references(calculation.getExpression())) {
                if (!dependencies.contains(reference)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "计算表达式引用未声明依赖: " + reference);
                }
            }
            List<String> calculationDependencies = new ArrayList<String>();
            for (String dependency : dependencies) {
                if (calculationNames.contains(dependency)) {
                    calculationDependencies.add(dependency);
                }
            }
            calculationGraph.put(calculation.getName(), calculationDependencies);
        }
        detectCycle(calculationGraph, "计算字段");
        for (JQuickHierarchy hierarchy : definition.getHierarchies()) {
            if (hierarchy == null || !notBlank(hierarchy.getName())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "层级名称不能为空");
            }
            List<String> levels = hierarchy.getDimensionNames();
            if (levels == null || levels.size() < 2) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "层级至少包含两个维度: " + hierarchy.getName());
            }
            Set<String> seen = new HashSet<String>();
            for (String level : levels) {
                if (!dimensionNames.contains(level)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "层级维度不存在: " + level);
                }
                if (!seen.add(level)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "层级维度重复: " + level);
                }
            }
        }
        Set<String> allSemanticNames = new LinkedHashSet<String>();
        allSemanticNames.addAll(dimensionNames);
        allSemanticNames.addAll(metricNames);
        allSemanticNames.addAll(calculationNames);
        for (JQuickQueryFilter filter : definition.getDefaultFilters()) {
            if (filter == null || !notBlank(filter.getField())) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "默认筛选字段不能为空");
            }
            if (!fieldNames.contains(filter.getField()) && !allSemanticNames.contains(filter.getField())) {
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "默认筛选字段不存在: " + filter.getField());
            }
        }
    }
    private static void registerOwner(Map<String, String> owners, String name, String owner) {
        String existing = owners.put(name, owner);
        if (existing != null && !existing.equals(owner)) {
            throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "语义字段命名冲突: " + name);
        }
    }

    private static void detectCycle(Map<String, List<String>> graph, String label) {
        Set<String> visited = new HashSet<String>();
        Set<String> visiting = new HashSet<String>();
        for (String node : graph.keySet()) {
            visit(node, graph, visited, visiting, label);
        }
    }

    private static void visit(String node, Map<String, List<String>> graph, Set<String> visited, Set<String> visiting, String label) {
        if (visiting.contains(node)) {
            throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CYCLE,
                    label + "形成循环依赖: " + node);
        }
        if (!visited.add(node)) {
            return;
        }
        visiting.add(node);
        List<String> dependencies = graph.get(node);
        if (dependencies != null) {
            for (String dependency : dependencies) {
                visit(dependency, graph, visited, visiting, label);
            }
        }
        visiting.remove(node);
    }

    private static boolean isDerived(JQuickMetric metric) {
        JQuickExpression expression = metric.getExpression();
        return expression != null && notBlank(expression.getSource());
    }

    private static List<String> references(JQuickExpression expression) {
        if (expression instanceof JQuickBISemanticExpression) {
            return ((JQuickBISemanticExpression) expression).getReferences();
        }
        if (expression == null || expression.getSource() == null) {
            return new ArrayList<String>();
        }
        List<String> result = new ArrayList<String>();
        Matcher matcher = REFERENCE.matcher(expression.getSource());
        while (matcher.find()) {
            result.add(matcher.group(1));
        }
        return result;
    }

    private static void requireText(String value, String label) {
        if (!notBlank(value)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, label + "不能为空");
        }
    }

    private static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
