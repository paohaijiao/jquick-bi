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
package io.github.paohaijiao.bi.designer.material;

import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import io.github.paohaijiao.bi.core.license.JQuickLicenseSupport;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 物料来源。元素定义取自 core 的 JQuickElementDefinition，图表类型取自 core 枚举，
 * 授权判定统一走 core 的 JQuickLicense，不直接依赖 AST 或 visual 实现。
 */
public final class JQuickBIDesignerMaterials {

    private JQuickBIDesignerMaterials() {
    }

    /**
     * 返回当前上下文允许拖拽的物料
     */
    public static List<JQuickBIMaterial> allowed(JQuickBIContext context) {
        if (context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "BI 上下文不能为 null");
        }
        List<JQuickBIMaterial> result = new ArrayList<JQuickBIMaterial>();
        List<JQuickElementDefinition> definitions = JQuickSpiRegistry.byPriority(JQuickElementDefinition.class);
        if (definitions != null) {
            for (JQuickElementDefinition definition : definitions) {
                if (definition == null || definition.getTag() == null) {
                    continue;
                }
                if (!allowed(definition.getFeatureKey(), definition.getFeatureTier(), context)) {
                    continue;
                }
                Map<String, Object> defaults = new LinkedHashMap<String, Object>();
                defaults.putAll(definition.defaultAttributes());
                result.add(new JQuickBIMaterial("element." + definition.getTag(), definition.getTag(), "element", definition.getTag(), null, definition.getFeatureTier(), definition.getFeatureKey(), defaults));
            }
        }
        for (JQuickChartType chartType : JQuickChartType.values()) {
            JQuickFeatureKey key = JQuickFeatureKey.of("chart." + chartType.name(), JQuickFeatureTier.FREE);
            if (!allowed(key, JQuickFeatureTier.FREE, context)) {
                continue;
            }
            Map<String, Object> defaults = new LinkedHashMap<String, Object>();
            defaults.put("chartType", chartType.name());
            result.add(new JQuickBIMaterial("chart." + chartType.name(), chartType.name(), "chart", null, chartType.name(), JQuickFeatureTier.FREE, key, defaults));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * 按标签查找物料默认属性
     */
    public static Map<String, Object> defaults(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        List<JQuickElementDefinition> definitions = JQuickSpiRegistry.byPriority(JQuickElementDefinition.class);
        if (definitions == null) {
            return Collections.emptyMap();
        }
        for (JQuickElementDefinition definition : definitions) {
            if (definition != null && tag.equals(definition.getTag())) {
                return new LinkedHashMap<String, Object>(definition.defaultAttributes());
            }
        }
        return Collections.emptyMap();
    }

    /**
     * 提交前复核元素描述涉及的能力是否已授权
     */
    public static void checkSpec(Map<String, Object> spec, JQuickBIContext context) {
        if (context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "BI 上下文不能为 null");
        }
        if (spec == null || spec.isEmpty()) {
            return;
        }
        String tag = text(spec, "tag");
        if (tag == null) {
            tag = text(spec, "elementTag");
        }
        if (tag == null && spec.get("elementType") != null) {
            tag = String.valueOf(spec.get("elementType")).toLowerCase();
        }
        if (tag != null) {
            List<JQuickElementDefinition> definitions =
                    JQuickSpiRegistry.byPriority(JQuickElementDefinition.class);
            if (definitions != null) {
                for (JQuickElementDefinition definition : definitions) {
                    if (definition != null && tag.equalsIgnoreCase(definition.getTag())) {
                        if (!allowed(definition.getFeatureKey(), definition.getFeatureTier(), context)) {
                            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "元素未授权: " + definition.getTag());
                        }
                        return;
                    }
                }
            }
        }
        Object properties = spec.get("properties");
        if (properties instanceof Map) {
            Object chartType = ((Map<?, ?>) properties).get("chartType");
            if (chartType != null) {
                JQuickFeatureKey key = JQuickFeatureKey.of("chart." + chartType,
                        JQuickFeatureTier.FREE);
                if (!allowed(key, JQuickFeatureTier.FREE, context)) {
                    throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "图表类型未授权: " + chartType);
                }
            }
        }
    }

    private static boolean allowed(JQuickFeatureKey key, JQuickFeatureTier tier, JQuickBIContext context) {
        if (key != null) {
            return JQuickLicenseSupport.isAllowed(key, context);
        }
        return JQuickLicenseSupport.isAllowed(tier == null ? JQuickFeatureTier.FREE : tier, context);
    }

    private static String text(Map<String, Object> values, String key) {
        Object value = values.get(key);
        return value instanceof String && !((String) value).trim().isEmpty() ? (String) value : null;
    }
}
