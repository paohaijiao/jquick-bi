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
package io.github.paohaijiao.bi.visual.binding;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.chart.config.JQuickAxis;
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.chart.config.JQuickSeries;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.visual.model.JQuickBIChartBuilder;
import io.github.paohaijiao.bi.visual.theme.JQuickBITheme;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 把画布绑定与核心数据集映射为图表模型。仅搬运已有数据值，不计算指标口径。
 */
public final class JQuickBIBindingMapper {

    private JQuickBIBindingMapper() {
    }

    /**
     * 映射绑定与数据集。
     */
    public static JQuickChart map(JQuickBinding binding, JQuickBIDataSet dataSet) {
        return map(null, binding, dataSet);
    }

    /**
     * 映射元素绑定与数据集。元素属性可以补充图表类型、标题、字段清单等选项。
     */
    public static JQuickChart map(JQuickCanvasElement element, JQuickBinding binding, JQuickBIDataSet dataSet) {
        Map<String, Object> options = merge(element, binding);
        JQuickChartType type = chartType(options);
        String title = string(options, "title", "");
        List<String> dimensions = fields(options, "dimensionFields", "dimensionField");
        List<String> measures = fields(options, "measureFields", "measureField");
        String groupField = string(options, "groupField", null);
        String theme = string(options, "theme", null);
        int width = integer(options, "width", 640);
        int height = integer(options, "height", 360);
        JQuickBIChartBuilder.Builder builder = JQuickBIChartBuilder.chart()
                .id(element == null ? "chart" : element.getId())
                .title(title)
                .type(type)
                .size(width, height)
                .theme(theme);
        List<JQuickAxis> axes = createAxes(type, dimensions, measures);
        for (JQuickAxis axis : axes) {
            builder.axis(axis);
        }

        List<JQuickSeries> series = createSeries(builder, type, dataSet,
                dimensions, measures, groupField, theme, options);
        for (JQuickSeries item : series) {
            builder.series(item);
        }
        return builder.build();
    }

    private static Map<String, Object> merge(JQuickCanvasElement element, JQuickBinding binding) {
        Map<String, Object> options = new LinkedHashMap<String, Object>();
        if (element != null && element.getProperties() != null) {
            options.putAll(element.getProperties());
        }
        if (binding != null && binding.getOptions() != null) {
            options.putAll(binding.getOptions());
        }
        return options;
    }

    private static JQuickChartType chartType(Map<String, Object> options) {
        Object value = options.get("chartType");
        if (value instanceof JQuickChartType) {
            return (JQuickChartType) value;
        }
        if (value == null) {
            return JQuickChartType.BAR;
        }
        String text = String.valueOf(value).toUpperCase(Locale.ROOT);
        try {
            return JQuickChartType.valueOf(text);
        } catch (IllegalArgumentException failure) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "图表类型不支持: " + value);
        }
    }

    private static List<JQuickAxis> createAxes(JQuickChartType type, List<String> dimensions, List<String> measures) {
        List<JQuickAxis> axes = new ArrayList<JQuickAxis>();
        if (type == JQuickChartType.TABLE) {
            return axes;
        }
        String dimensionName = dimensions.isEmpty() ? "category" : join(dimensions);
        axes.add(JQuickBIChartBuilder.axis(dimensionName, "category", "bottom", fieldMeta(dimensionName, JQuickDataType.STRING)));
        String measureName = measures.isEmpty() ? "value" : measures.get(0);
        axes.add(JQuickBIChartBuilder.axis(measureName, "value", "left", fieldMeta(measureName, JQuickDataType.DECIMAL)));
        return axes;
    }

    private static List<JQuickSeries> createSeries(JQuickBIChartBuilder.Builder builder, JQuickChartType type, JQuickBIDataSet dataSet, List<String> dimensions, List<String> measures, String groupField, String theme, Map<String, Object> options) {
        JQuickBIDataTable table = dataSet == null || dataSet.tableCount() == 0 ? null : dataSet.firstTable();
        if (table == null || table.rowCount() == 0) {
            return Collections.emptyList();
        }
        List<String> columns = new ArrayList<String>();
        for (JQuickBIColumn column : table.getColumns()) {
            columns.add(column.getName());
        }
        List<String> safeDimensions = dimensions.isEmpty() ? Collections.singletonList(columns.get(0)) : existing(dimensions, columns);
        List<String> safeMeasures = measures.isEmpty() ? defaultMeasures(columns, safeDimensions) : existing(measures, columns);
        if (safeMeasures.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> groups = groupField == null || !columns.contains(groupField) ? Collections.<String>singleton("") : collectGroups(table, groupField);
        Map<String, List<Object>> grouped = new LinkedHashMap<String, List<Object>>();
        for (String group : groups) {
            grouped.put(group, new ArrayList<Object>());
        }
        List<Object> categories = new ArrayList<Object>(table.rowCount());
        for (JQuickBIRow row : table.getRows()) {
            categories.add(category(row, safeDimensions));
            String group = groupField == null || !columns.contains(groupField) ? "" : String.valueOf(value(row, groupField));
            List<Object> values = grouped.get(group);
            if (values == null) {
                values = new ArrayList<Object>();
                grouped.put(group, values);
            }
            values.add(row);
        }

        List<JQuickSeries> result = new ArrayList<JQuickSeries>();
        JQuickBITheme resolved = io.github.paohaijiao.bi.visual.theme.JQuickBIThemeRegistry.resolve(theme, options);
        int colorIndex = 0;
        for (String measure : safeMeasures) {
            for (Map.Entry<String, List<Object>> entry : grouped.entrySet()) {
                String group = entry.getKey();
                List<Object> rows = entry.getValue();
                List<Object> data = new ArrayList<Object>(rows.size());
                for (Object item : rows) {
                    JQuickBIRow row = (JQuickBIRow) item;
                    Object measureValue = type == JQuickChartType.TABLE ? String.valueOf(value(row, measure)) : value(row, measure);
                    data.add(measureValue);
                }
                String name = group.isEmpty() ? measure : measure + " [" + group + "]";
                result.add(JQuickBIChartBuilder.series(name, type.name().toLowerCase(Locale.ROOT), group, resolved.color(colorIndex++), data));
            }
        }
        builder.option("categories", categories);
        return result;
    }

    private static Object category(JQuickBIRow row, List<String> dimensions) {
        if (dimensions.size() == 1) {
            return value(row, dimensions.get(0));
        }
        StringBuilder out = new StringBuilder();
        for (String dimension : dimensions) {
            if (out.length() > 0) {
                out.append(" / ");
            }
            out.append(value(row, dimension));
        }
        return out.toString();
    }

    private static Object value(JQuickBIRow row, String field) {
        try {
            Object value = row.get(field);
            return value == null ? "" : value;
        } catch (RuntimeException failure) {
            return "";
        }
    }

    private static Set<String> collectGroups(JQuickBIDataTable table, String groupField) {
        Set<String> groups = new LinkedHashSet<String>();
        for (JQuickBIRow row : table.getRows()) {
            groups.add(String.valueOf(value(row, groupField)));
        }
        return groups;
    }

    private static List<String> defaultMeasures(List<String> columns, List<String> dimensions) {
        List<String> result = new ArrayList<String>();
        for (String column : columns) {
            if (!dimensions.contains(column)) {
                result.add(column);
            }
        }
        if (result.isEmpty() && !columns.isEmpty()) {
            result.add(columns.get(0));
        }
        return result;
    }

    private static List<String> existing(List<String> candidates, List<String> columns) {
        List<String> result = new ArrayList<String>();
        for (String candidate : candidates) {
            if (columns.contains(candidate)) {
                result.add(candidate);
            }
        }
        return result;
    }

    private static JQuickFieldMeta fieldMeta(String name, JQuickDataType type) {
        return new JQuickFieldMeta(name, name, type, true);
    }

    private static String join(List<String> values) {
        StringBuilder out = new StringBuilder();
        for (String value : values) {
            if (out.length() > 0) {
                out.append(" / ");
            }
            out.append(value);
        }
        return out.toString();
    }

    private static String string(Map<String, Object> options, String key, String fallback) {
        Object value = options.get(key);
        return value == null ? fallback : String.valueOf(value);
    }

    private static int integer(Map<String, Object> options, String key, int fallback) {
        Object value = options.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private static List<String> fields(Map<String, Object> options, String plural, String singular) {
        Object value = options.get(plural);
        if (value == null) {
            value = options.get(singular);
        }
        List<String> result = new ArrayList<String>();
        if (value instanceof List) {
            for (Object item : (List<?>) value) {
                if (item != null && !String.valueOf(item).trim().isEmpty()) {
                    result.add(String.valueOf(item));
                }
            }
        } else if (value != null && !String.valueOf(value).trim().isEmpty()) {
            result.addAll(Arrays.asList(String.valueOf(value).split(",")));
        }
        List<String> trimmed = new ArrayList<String>();
        for (String item : result) {
            String text = item.trim();
            if (!text.isEmpty()) {
                trimmed.add(text);
            }
        }
        return trimmed;
    }
}
