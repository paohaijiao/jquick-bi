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
package io.github.paohaijiao.bi.semantic.definition;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.semantic.*;
import io.github.paohaijiao.bi.semantic.document.JQuickBIDataSetDefinitionDocument;
import io.github.paohaijiao.bi.semantic.model.JQuickBICalculation;
import io.github.paohaijiao.bi.semantic.model.JQuickBIDimension;
import io.github.paohaijiao.bi.semantic.model.JQuickBIHierarchy;
import io.github.paohaijiao.bi.semantic.model.JQuickBIMetric;
import io.github.paohaijiao.bi.semantic.snapshot.JQuickBIDefinitionSnapshot;
import io.github.paohaijiao.bi.semantic.validation.JQuickBISemanticValidator;

import java.util.*;

/**
 * 数据集定义领域实现。维护字段、维度、度量、计算字段、层级与口径快照。
 */
public class JQuickBIDataSetDefinition implements JQuickDataSetDefinition {

    private String id;

    private String name;

    private String dataSourceRef;

    private String sourceType;

    private String description;

    private long version = 1;

    private Map<String, String> tags = new LinkedHashMap<String, String>();

    private List<JQuickFieldMeta> fields = new ArrayList<JQuickFieldMeta>();

    private List<JQuickBIDimension> dimensions = new ArrayList<JQuickBIDimension>();

    private List<JQuickBIMetric> metrics = new ArrayList<JQuickBIMetric>();

    private List<JQuickBICalculation> calculations = new ArrayList<JQuickBICalculation>();

    private List<JQuickBIHierarchy> hierarchies = new ArrayList<JQuickBIHierarchy>();

    private List<JQuickQueryFilter> defaultFilters = new ArrayList<JQuickQueryFilter>();

    private List<JQuickBIDefinitionSnapshot> snapshots = new ArrayList<JQuickBIDefinitionSnapshot>();

    public JQuickBIDataSetDefinition(String id, String name, String dataSourceRef, String sourceType) {
        setIdValue(id);
        setNameValue(name);
        if (dataSourceRef == null || dataSourceRef.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据源引用不能为空");
        }
        if (sourceType == null || sourceType.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "来源类型不能为空");
        }
        this.dataSourceRef = dataSourceRef;
        this.sourceType = sourceType;
        JQuickBISemanticValidator.validate(this);
        snapshots.add(createSnapshot());
    }

    public static JQuickBIDataSetDefinition fromDocument(JQuickBIDataSetDefinitionDocument document) {
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义文档不能为 null");
        }
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition(document.getId(), document.getName(), document.getDataSourceRef(), document.getSourceType());
        definition.description = document.getDescription();
        definition.version = document.getVersion();
        definition.tags = new LinkedHashMap<String, String>(document.getTags());
        definition.fields = new ArrayList<JQuickFieldMeta>();
        for (JQuickFieldMeta field : document.getFields()) {
            definition.fields.add(copyField(field));
        }
        definition.dimensions = new ArrayList<JQuickBIDimension>();
        for (int i = 0; i < document.getDimensions().size(); i++) {
            definition.dimensions.add(document.getDimensions().get(i).toDimension());
        }
        definition.metrics = new ArrayList<JQuickBIMetric>();
        for (int i = 0; i < document.getMetrics().size(); i++) {
            definition.metrics.add(document.getMetrics().get(i).toMetric());
        }
        definition.calculations = new ArrayList<JQuickBICalculation>();
        for (int i = 0; i < document.getCalculations().size(); i++) {
            definition.calculations.add(document.getCalculations().get(i).toCalculation());
        }
        definition.hierarchies = new ArrayList<JQuickBIHierarchy>();
        for (int i = 0; i < document.getHierarchies().size(); i++) {
            definition.hierarchies.add(document.getHierarchies().get(i).toHierarchy());
        }
        definition.defaultFilters = new ArrayList<JQuickQueryFilter>();
        for (int i = 0; i < document.getDefaultFilters().size(); i++) {
            definition.defaultFilters.add(document.getDefaultFilters().get(i).toFilter());
        }
        definition.snapshots = new ArrayList<JQuickBIDefinitionSnapshot>(document.getSnapshots());
        JQuickBISemanticValidator.validate(definition);
        return definition;
    }

    private static JQuickFieldMeta copyField(JQuickFieldMeta field) {
        JQuickFieldMeta copy = new JQuickFieldMeta();
        copy.setName(field.getName());
        copy.setLabel(field.getLabel());
        copy.setDataType(field.getDataType());
        copy.setNullable(field.isNullable());
        return copy;
    }

    private static void requireType(Object value) {
        if (value == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "语义对象不能为 null");
        }
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    public JQuickBIDataSetDefinition setName(final String name) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                setNameValue(name);
            }
        });
        return this;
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
        return Collections.unmodifiableList(new ArrayList<JQuickFieldMeta>(fields));
    }

    @Override
    public List<JQuickDimension> getDimensions() {
        return Collections.unmodifiableList(new ArrayList<JQuickDimension>(dimensions));
    }

    @Override
    public List<JQuickMetric> getMetrics() {
        return Collections.unmodifiableList(new ArrayList<JQuickMetric>(metrics));
    }

    @Override
    public List<JQuickCalculation> getCalculations() {
        return Collections.unmodifiableList(new ArrayList<JQuickCalculation>(calculations));
    }

    @Override
    public List<JQuickHierarchy> getHierarchies() {
        return Collections.unmodifiableList(new ArrayList<JQuickHierarchy>(hierarchies));
    }

    @Override
    public List<JQuickQueryFilter> getDefaultFilters() {
        return Collections.unmodifiableList(new ArrayList<JQuickQueryFilter>(defaultFilters));
    }

    @Override
    public long getVersion() {
        return version;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public JQuickBIDataSetDefinition setDescription(final String description) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                JQuickBIDataSetDefinition.this.description = description;
            }
        });
        return this;
    }

    @Override
    public Map<String, String> getTags() {
        return Collections.unmodifiableMap(new LinkedHashMap<String, String>(tags));
    }

    public JQuickBIDataSetDefinition setTags(final Map<String, String> tags) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                JQuickBIDataSetDefinition.this.tags = tags == null
                        ? new LinkedHashMap<String, String>()
                        : new LinkedHashMap<String, String>(tags);
            }
        });
        return this;
    }

    public List<JQuickBIDefinitionSnapshot> getSnapshots() {
        return Collections.unmodifiableList(new ArrayList<JQuickBIDefinitionSnapshot>(snapshots));
    }

    public JQuickBIDataSetDefinition addField(final JQuickFieldMeta field) {
        if (field == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段元数据不能为 null");
        }
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                for (JQuickFieldMeta existing : fields) {
                    if (existing.getName().equals(field.getName())) {
                        throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "字段标识重复: " + field.getName());
                    }
                }
                fields.add(copyField(field));
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition updateField(final JQuickFieldMeta field) {
        if (field == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段元数据不能为 null");
        }
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < fields.size(); i++) {
                    if (fields.get(i).getName().equals(field.getName())) {
                        fields.set(i, copyField(field));
                        return;
                    }
                }
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "字段不存在: " + field.getName());
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition removeField(final String name) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                if (!removeFieldByName(name)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "字段不存在: " + name);
                }
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition addDimension(final JQuickBIDimension dimension) {
        requireType(dimension);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                if (findDimension(dimension.getName()) != null) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "维度标识重复: " + dimension.getName());
                }
                dimensions.add(dimension);
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition updateDimension(final JQuickBIDimension dimension) {
        requireType(dimension);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < dimensions.size(); i++) {
                    if (dimensions.get(i).getName().equals(dimension.getName())) {
                        dimensions.set(i, dimension);
                        return;
                    }
                }
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "维度不存在: " + dimension.getName());
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition removeDimension(final String name) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                JQuickBIDimension dimension = findDimension(name);
                if (dimension == null || !dimensions.remove(dimension)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "维度不存在: " + name);
                }
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition addMetric(final JQuickBIMetric metric) {
        requireType(metric);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                if (findMetric(metric.getName()) != null) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "度量标识重复: " + metric.getName());
                }
                metrics.add(metric);
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition updateMetric(final JQuickBIMetric metric) {
        requireType(metric);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < metrics.size(); i++) {
                    if (metrics.get(i).getName().equals(metric.getName())) {
                        metrics.set(i, metric);
                        return;
                    }
                }
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "度量不存在: " + metric.getName());
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition removeMetric(final String name) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                JQuickBIMetric metric = findMetric(name);
                if (metric == null || !metrics.remove(metric)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "度量不存在: " + name);
                }
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition addCalculation(final JQuickBICalculation calculation) {
        requireType(calculation);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                if (findCalculation(calculation.getName()) != null) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "计算字段标识重复: " + calculation.getName());
                }
                calculations.add(calculation);
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition updateCalculation(final JQuickBICalculation calculation) {
        requireType(calculation);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < calculations.size(); i++) {
                    if (calculations.get(i).getName().equals(calculation.getName())) {
                        calculations.set(i, calculation);
                        return;
                    }
                }
                throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "计算字段不存在: " + calculation.getName());
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition removeCalculation(final String name) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                JQuickBICalculation calculation = findCalculation(name);
                if (calculation == null || !calculations.remove(calculation)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "计算字段不存在: " + name);
                }
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition addHierarchy(final JQuickBIHierarchy hierarchy) {
        requireType(hierarchy);
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                if (findHierarchy(hierarchy.getName()) != null) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "层级标识重复: " + hierarchy.getName());
                }
                hierarchies.add(hierarchy);
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition removeHierarchy(final String name) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                JQuickBIHierarchy hierarchy = findHierarchy(name);
                if (hierarchy == null || !hierarchies.remove(hierarchy)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "层级不存在: " + name);
                }
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition addDefaultFilter(final JQuickQueryFilter filter) {
        if (filter == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "默认筛选条件不能为 null");
        }
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                defaultFilters.add(new JQuickQueryFilter(
                        filter.getField(), filter.getOperator(), filter.getValue()));
            }
        });
        return this;
    }

    public JQuickBIDataSetDefinition removeDefaultFilter(final String field) {
        mutateAndCommit(new Runnable() {
            @Override
            public void run() {
                java.util.Iterator<JQuickQueryFilter> iterator = defaultFilters.iterator();
                boolean removed = false;
                while (iterator.hasNext()) {
                    if (iterator.next().getField().equals(field)) {
                        iterator.remove();
                        removed = true;
                    }
                }
                if (!removed) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "默认筛选字段不存在: " + field);
                }
            }
        });
        return this;
    }

    public void checkVersion(long expectedVersion) {
        if (expectedVersion != version) {
            throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_CONFLICT, "数据集定义版本冲突: expected=" + expectedVersion + ", current=" + version);
        }
    }

    /**
     * 生成当前口径的不可变快照。
     *
     * @return 定义快照
     */
    public JQuickBIDefinitionSnapshot createSnapshot() {
        return JQuickBIDefinitionSnapshot.fromDefinition(this);
    }

    public JQuickBIDefinitionSnapshot getSnapshot(long targetVersion) {
        for (JQuickBIDefinitionSnapshot snapshot : snapshots) {
            if (snapshot.getVersion() == targetVersion) {
                return snapshot;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "定义版本不存在: " + targetVersion);
    }

    /**
     * 按快照还原定义，用于历史口径复现。
     *
     * @param targetVersion 快照版本
     * @return 还原后的数据集定义
     */
    public JQuickBIDataSetDefinition definitionAt(long targetVersion) {
        return getSnapshot(targetVersion).toDefinition();
    }

    public JQuickBIDataSetDefinitionDocument toDocument() {
        return JQuickBIDataSetDefinitionDocument.fromDefinition(this);
    }

    public JQuickBIDimension findDimension(String name) {
        for (JQuickBIDimension dimension : dimensions) {
            if (dimension.getName().equals(name)) {
                return dimension;
            }
        }
        return null;
    }

    public JQuickBIMetric findMetric(String name) {
        for (JQuickBIMetric metric : metrics) {
            if (metric.getName().equals(name)) {
                return metric;
            }
        }
        return null;
    }

    public JQuickBICalculation findCalculation(String name) {
        for (JQuickBICalculation calculation : calculations) {
            if (calculation.getName().equals(name)) {
                return calculation;
            }
        }
        return null;
    }

    public JQuickBIHierarchy findHierarchy(String name) {
        for (JQuickBIHierarchy hierarchy : hierarchies) {
            if (hierarchy.getName().equals(name)) {
                return hierarchy;
            }
        }
        return null;
    }

    private void setIdValue(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义标识不能为空");
        }
        this.id = id;
    }

    private void setNameValue(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义名称不能为空");
        }
        this.name = name;
    }

    private boolean removeFieldByName(String name) {
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).getName().equals(name)) {
                fields.remove(i);
                return true;
            }
        }
        return false;
    }

    private void mutateAndCommit(Runnable mutation) {
        List<JQuickFieldMeta> oldFields = new ArrayList<JQuickFieldMeta>(fields);
        List<JQuickBIDimension> oldDimensions = new ArrayList<JQuickBIDimension>(dimensions);
        List<JQuickBIMetric> oldMetrics = new ArrayList<JQuickBIMetric>(metrics);
        List<JQuickBICalculation> oldCalculations = new ArrayList<JQuickBICalculation>(calculations);
        List<JQuickBIHierarchy> oldHierarchies = new ArrayList<JQuickBIHierarchy>(hierarchies);
        List<JQuickQueryFilter> oldFilters = new ArrayList<JQuickQueryFilter>(defaultFilters);
        Map<String, String> oldTags = new LinkedHashMap<String, String>(tags);
        String oldName = name;
        String oldDescription = description;
        try {
            mutation.run();
            JQuickBISemanticValidator.validate(this);
            version++;
            snapshots.add(createSnapshot());
        } catch (RuntimeException error) {
            fields = oldFields;
            dimensions = oldDimensions;
            metrics = oldMetrics;
            calculations = oldCalculations;
            hierarchies = oldHierarchies;
            defaultFilters = oldFilters;
            tags = oldTags;
            name = oldName;
            description = oldDescription;
            throw error;
        }
    }
}
