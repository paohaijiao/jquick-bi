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
package io.github.paohaijiao.bi.interact.link;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.semantic.JQuickHierarchy;

import java.util.List;
import java.util.Map;

/**
 * 下钻参数解析。层级定义来自语义层的 JQuickHierarchy 接口实例。
 *
 * <p>线程安全：静态解析，不持有可变共享状态。</p>
 */
public final class JQuickBIDrillResolver {

    private JQuickBIDrillResolver() {
    }

    /**
     * 解析下钻维度
     */
    public static JQuickBIDrillResolution resolve(JQuickInteraction interaction, JQuickBIContext context) {
        if (interaction == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互协议与上下文均不能为 null");
        }
        Map<String, Object> params = interaction.getParams();
        int level = params.get("level") instanceof Number ? ((Number) params.get("level")).intValue() : parseInt(params.get("level"));
        if (level < 0) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "下钻层级不能为负数");
        }
        Object hierarchyValue = params.get("hierarchy");
        JQuickHierarchy hierarchy = hierarchyValue instanceof JQuickHierarchy ? (JQuickHierarchy) hierarchyValue : null;
        String hierarchyName = params.get("hierarchyName") instanceof String
                ? ((String) params.get("hierarchyName")).trim() : null;
        if (hierarchy == null && hierarchyName != null && !hierarchyName.isEmpty()) {
            hierarchy = findHierarchy(context, hierarchyName);
        }
        if (hierarchy == null && params.get("hierarchy") instanceof String) {
            hierarchy = findHierarchy(context, String.valueOf(params.get("hierarchy")).trim());
        }
        String dimension = params.get("dimension") instanceof String ? ((String) params.get("dimension")).trim() : null;
        if (hierarchy != null) {
            List<String> dimensions = hierarchy.getDimensionNames();
            if (dimensions == null || dimensions.isEmpty()) {
                throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "层级未配置维度: " + hierarchy.getName());
            }
            if (level >= dimensions.size()) {
                throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "下钻层级越界: " + level + " / " + dimensions.size());
            }
            dimension = dimensions.get(level);
        }
        if (dimension == null || dimension.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "下钻维度不能为空");
        }
        String value = params.get("value") instanceof String ? (String) params.get("value") : null;
        return new JQuickBIDrillResolution(hierarchyName(hierarchy, hierarchyName),
                dimension, level, value);
    }

    private static JQuickHierarchy findHierarchy(JQuickBIContext context, String name) {
        Object direct = context.getVariable(name);
        if (direct instanceof JQuickHierarchy) {
            return (JQuickHierarchy) direct;
        }
        direct = context.getAttribute(name);
        if (direct instanceof JQuickHierarchy) {
            return (JQuickHierarchy) direct;
        }
        Object registry = context.getVariable("hierarchies");
        if (registry instanceof Map<?, ?>) {
            Object found = ((Map<?, ?>) registry).get(name);
            if (found instanceof JQuickHierarchy) {
                return (JQuickHierarchy) found;
            }
        }
        registry = context.getAttribute("hierarchies");
        if (registry instanceof Map<?, ?>) {
            Object found = ((Map<?, ?>) registry).get(name);
            if (found instanceof JQuickHierarchy) {
                return (JQuickHierarchy) found;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "层级不存在: " + name);
    }

    private static String hierarchyName(JQuickHierarchy hierarchy, String declared) {
        if (declared != null && !declared.isEmpty()) {
            return declared;
        }
        return hierarchy == null ? null : hierarchy.getName();
    }

    private static int parseInt(Object value) {
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException failure) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "下钻层级不是合法整数", failure);
        }
    }
}
