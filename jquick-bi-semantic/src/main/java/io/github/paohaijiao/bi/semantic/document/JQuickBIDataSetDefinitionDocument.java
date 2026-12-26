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
package io.github.paohaijiao.bi.semantic.document;

import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.semantic.JQuickDataSetDefinition;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.snapshot.JQuickBIDefinitionSnapshot;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据集定义的持久化文档。
 */
@Data
public class JQuickBIDataSetDefinitionDocument {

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

    private List<JQuickBIDefinitionSnapshot> snapshots = new ArrayList<JQuickBIDefinitionSnapshot>();

    public static JQuickBIDataSetDefinitionDocument fromDefinition(JQuickDataSetDefinition definition) {
        JQuickBIDefinitionSnapshot snapshot = JQuickBIDefinitionSnapshot.fromDefinition(definition);
        JQuickBIDataSetDefinitionDocument document = snapshot.toDocument();
        if (definition instanceof JQuickBIDataSetDefinition) {
            document.setSnapshots(((JQuickBIDataSetDefinition) definition).getSnapshots());
        }
        return document;
    }

    public JQuickBIDataSetDefinition toDefinition() {
        return JQuickBIDataSetDefinition.fromDocument(this);
    }

    public void setTags(Map<String, String> tags) {
        this.tags = tags == null ? new LinkedHashMap<String, String>() : new LinkedHashMap<String, String>(tags);
    }

    public void setFields(List<JQuickFieldMeta> fields) {
        this.fields = fields == null ? new ArrayList<JQuickFieldMeta>() : new ArrayList<JQuickFieldMeta>(fields);
    }

    public void setDimensions(List<JQuickBIDimensionDocument> dimensions) {
        this.dimensions = dimensions == null ? new ArrayList<JQuickBIDimensionDocument>() : new ArrayList<JQuickBIDimensionDocument>(dimensions);
    }

    public void setMetrics(List<JQuickBIMetricDocument> metrics) {
        this.metrics = metrics == null ? new ArrayList<JQuickBIMetricDocument>() : new ArrayList<JQuickBIMetricDocument>(metrics);
    }

    public void setCalculations(List<JQuickBICalculationDocument> calculations) {
        this.calculations = calculations == null ? new ArrayList<JQuickBICalculationDocument>() : new ArrayList<JQuickBICalculationDocument>(calculations);
    }

    public void setHierarchies(List<JQuickBIHierarchyDocument> hierarchies) {
        this.hierarchies = hierarchies == null ? new ArrayList<JQuickBIHierarchyDocument>() : new ArrayList<JQuickBIHierarchyDocument>(hierarchies);
    }

    public void setDefaultFilters(List<JQuickBIQueryFilterDocument> defaultFilters) {
        this.defaultFilters = defaultFilters == null ? new ArrayList<JQuickBIQueryFilterDocument>() : new ArrayList<JQuickBIQueryFilterDocument>(defaultFilters);
    }

    public void setSnapshots(List<JQuickBIDefinitionSnapshot> snapshots) {
        this.snapshots = snapshots == null ? new ArrayList<JQuickBIDefinitionSnapshot>() : new ArrayList<JQuickBIDefinitionSnapshot>(snapshots);
    }
}
