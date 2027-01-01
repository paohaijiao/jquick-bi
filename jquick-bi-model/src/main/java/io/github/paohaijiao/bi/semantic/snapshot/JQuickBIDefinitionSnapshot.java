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
package io.github.paohaijiao.bi.semantic.snapshot;

import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.semantic.JQuickDataSetDefinition;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.document.*;
import lombok.Data;

import java.util.*;

/**
 * 数据集定义的不可变口径快照。
 */
@Data
public class JQuickBIDefinitionSnapshot {

    private String id;

    private String name;

    private String dataSourceRef;

    private String sourceType;

    private String description;

    private long version;

    private Map<String, String> tags = new LinkedHashMap<String, String>();

    private List<JQuickFieldMeta> fields = new ArrayList<JQuickFieldMeta>();

    private List<JQuickBIDimensionDocument> dimensions = new ArrayList<JQuickBIDimensionDocument>();

    private List<JQuickBIMetricDocument> metrics = new ArrayList<JQuickBIMetricDocument>();

    private List<JQuickBICalculationDocument> calculations = new ArrayList<JQuickBICalculationDocument>();

    private List<JQuickBIHierarchyDocument> hierarchies = new ArrayList<JQuickBIHierarchyDocument>();

    private List<JQuickBIQueryFilterDocument> defaultFilters = new ArrayList<JQuickBIQueryFilterDocument>();

    public static JQuickBIDefinitionSnapshot fromDefinition(JQuickDataSetDefinition definition) {
        JQuickBIDefinitionSnapshot snapshot = new JQuickBIDefinitionSnapshot();
        snapshot.id = definition.getId();
        snapshot.name = definition.getName();
        snapshot.dataSourceRef = definition.getDataSourceRef();
        snapshot.sourceType = definition.getSourceType();
        snapshot.description = definition.getDescription();
        snapshot.version = definition.getVersion();
        snapshot.tags = new LinkedHashMap<String, String>(definition.getTags());
        for (JQuickFieldMeta field : definition.getFields()) {
            snapshot.fields.add(copyField(field));
        }
        for (int i = 0; i < definition.getDimensions().size(); i++) {
            snapshot.dimensions.add(JQuickBIDimensionDocument.fromDimension(definition.getDimensions().get(i)));
        }
        for (int i = 0; i < definition.getMetrics().size(); i++) {
            snapshot.metrics.add(JQuickBIMetricDocument.fromMetric(definition.getMetrics().get(i)));
        }
        for (int i = 0; i < definition.getCalculations().size(); i++) {
            snapshot.calculations.add(JQuickBICalculationDocument.fromCalculation(definition.getCalculations().get(i)));
        }
        for (int i = 0; i < definition.getHierarchies().size(); i++) {
            snapshot.hierarchies.add(JQuickBIHierarchyDocument.fromHierarchy(definition.getHierarchies().get(i)));
        }
        for (int i = 0; i < definition.getDefaultFilters().size(); i++) {
            snapshot.defaultFilters.add(JQuickBIQueryFilterDocument.fromFilter(definition.getDefaultFilters().get(i)));
        }
        return snapshot;
    }

    private static JQuickFieldMeta copyField(JQuickFieldMeta field) {
        JQuickFieldMeta copy = new JQuickFieldMeta();
        copy.setName(field.getName());
        copy.setLabel(field.getLabel());
        copy.setDataType(field.getDataType());
        copy.setNullable(field.isNullable());
        return copy;
    }

    /**
     * 生成仅包含当前口径的定义文档。
     *
     * @return 定义文档
     */
    public JQuickBIDataSetDefinitionDocument toDocument() {
        JQuickBIDataSetDefinitionDocument document = new JQuickBIDataSetDefinitionDocument();
        document.setId(id);
        document.setName(name);
        document.setDataSourceRef(dataSourceRef);
        document.setSourceType(sourceType);
        document.setDescription(description);
        document.setVersion(version);
        document.setTags(tags);
        document.setFields(fields);
        document.setDimensions(dimensions);
        document.setMetrics(metrics);
        document.setCalculations(calculations);
        document.setHierarchies(hierarchies);
        document.setDefaultFilters(defaultFilters);
        return document;
    }

    /**
     * 还原为该快照对应的数据集定义。
     *
     * @return 数据集定义
     */
    public JQuickBIDataSetDefinition toDefinition() {
        return JQuickBIDataSetDefinition.fromDocument(toDocument());
    }

    public Map<String, String> getTags() {
        return Collections.unmodifiableMap(tags);
    }

    public void setTags(Map<String, String> tags) {
        this.tags = tags == null ? new LinkedHashMap<String, String>() : new LinkedHashMap<String, String>(tags);
    }

    public List<JQuickFieldMeta> getFields() {
        return Collections.unmodifiableList(fields);
    }

    public void setFields(List<JQuickFieldMeta> fields) {
        this.fields = fields == null ? new ArrayList<JQuickFieldMeta>() : new ArrayList<JQuickFieldMeta>(fields);
    }

    public List<JQuickBIDimensionDocument> getDimensions() {
        return Collections.unmodifiableList(dimensions);
    }

    public void setDimensions(List<JQuickBIDimensionDocument> dimensions) {
        this.dimensions = dimensions == null ? new ArrayList<JQuickBIDimensionDocument>() : new ArrayList<JQuickBIDimensionDocument>(dimensions);
    }

    public List<JQuickBIMetricDocument> getMetrics() {
        return Collections.unmodifiableList(metrics);
    }

    public void setMetrics(List<JQuickBIMetricDocument> metrics) {
        this.metrics = metrics == null ? new ArrayList<JQuickBIMetricDocument>() : new ArrayList<JQuickBIMetricDocument>(metrics);
    }

    public List<JQuickBICalculationDocument> getCalculations() {
        return Collections.unmodifiableList(calculations);
    }

    public void setCalculations(List<JQuickBICalculationDocument> calculations) {
        this.calculations = calculations == null ? new ArrayList<JQuickBICalculationDocument>() : new ArrayList<JQuickBICalculationDocument>(calculations);
    }

    public List<JQuickBIHierarchyDocument> getHierarchies() {
        return Collections.unmodifiableList(hierarchies);
    }

    public void setHierarchies(List<JQuickBIHierarchyDocument> hierarchies) {
        this.hierarchies = hierarchies == null ? new ArrayList<JQuickBIHierarchyDocument>() : new ArrayList<JQuickBIHierarchyDocument>(hierarchies);
    }

    public List<JQuickBIQueryFilterDocument> getDefaultFilters() {
        return Collections.unmodifiableList(defaultFilters);
    }

    public void setDefaultFilters(List<JQuickBIQueryFilterDocument> defaultFilters) {
        this.defaultFilters = defaultFilters == null ? new ArrayList<JQuickBIQueryFilterDocument>() : new ArrayList<JQuickBIQueryFilterDocument>(defaultFilters);
    }
}
