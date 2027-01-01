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
package io.github.paohaijiao.bi.data.binding;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 数据绑定校验。只检查引用关系，不执行查询。
 */
public final class JQuickBIBindingValidator {

    private static final Pattern REFERENCE = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_.]*)\\}");

    private JQuickBIBindingValidator() {
    }

    /**
     * 校验绑定引用是否存在。
     *
     * @param binding    绑定配置
     * @param fields     可用语义字段，传 null 时跳过字段存在性校验
     * @param parameters 可用参数，传 null 时跳过参数存在性校验
     */
    public static void validate(JQuickBinding binding, Collection<String> fields, Collection<String> parameters) {
        if (binding == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据绑定不能为 null");
        }
        boolean hasDataSet = notBlank(binding.getDataSetDefinitionId());
        boolean hasField = notBlank(binding.getField());
        boolean hasParameter = notBlank(binding.getParameterName());
        JQuickExpression expression = binding.getExpression();
        boolean hasExpression = expression != null && notBlank(expression.getSource());
        if (!hasDataSet && !hasParameter && !hasExpression) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "绑定至少需要数据集定义、参数或表达式之一");
        }
        if (hasField && !hasDataSet) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "绑定字段必须指定数据集定义");
        }
        if (hasField && fields != null && !fields.contains(binding.getField())) {
            throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "语义字段不存在: " + binding.getField());
        }
        if (hasParameter && parameters != null && !parameters.contains(binding.getParameterName())) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "绑定参数不存在: " + binding.getParameterName());
        }
        if (hasExpression) {
            Set<String> available = new LinkedHashSet<String>();
            if (fields != null) {
                available.addAll(fields);
            }
            if (parameters != null) {
                available.addAll(parameters);
            }
            for (String reference : references(expression)) {
                if (!available.isEmpty() && !available.contains(reference)) {
                    throw JQuickBIException.of(JQuickErrorCode.SEMANTIC_FIELD_MISSING, "表达式引用不存在: " + reference);
                }
            }
        }
    }

    private static List<String> references(JQuickExpression expression) {
        if (expression instanceof JQuickBIExpression) {
            return ((JQuickBIExpression) expression).getReferences();
        }
        String source = expression.getSource();
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<String>();
        Matcher matcher = REFERENCE.matcher(source);
        while (matcher.find()) {
            result.add(matcher.group(1));
        }
        return result;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
