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
package io.github.paohaijiao.bi.interact.protocol;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.semantic.JQuickHierarchy;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;

/**
 * 交互参数校验。分发器在调用处理器之前完成类型级与通用字段校验。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBIInteractionValidator {

    private JQuickBIInteractionValidator() {
    }

    /**
     * 校验交互协议。

     */
    public static void validate(JQuickInteraction interaction, JQuickBIContext context) {
        if (interaction == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互协议与上下文均不能为 null");
        }
        if (interaction.getType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "交互类型不能为空");
        }
        JQuickBIInteractionSecurity.requireText(interaction.getTargetId(), "targetId", 256);
        JQuickBIInteractionSecurity.requireText(interaction.getTraceId(), "traceId", 256);
        if (interaction.getCanvasVersion() < 0) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "画布版本不能为负数");
        }
        if (interaction.getSourceCanvasId() != null) {
            JQuickBIInteractionSecurity.requireText(interaction.getSourceCanvasId(), "sourceCanvasId", 256);
        }
        Map<String, Object> params = interaction.getParams();
        if (params == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互参数不能为 null");
        }
        switch (interaction.getType()) {
            case FILTER:
                validateFilter(params);
                break;
            case DRILL:
                validateDrill(params);
                break;
            case LINK:
                validateLink(params);
                break;
            case SORT:
                validateSort(params);
                break;
            case PAGE:
                validatePage(params);
                break;
            case REFRESH:
                validateRefresh(params);
                break;
            case EDIT:
                validateEdit(interaction, params);
                break;
            default:
                throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID,
                        "交互类型未纳入校验: " + interaction.getType().name());
        }
    }

    /**
     * 判断参数是否为空值。
     *
     * @param params 参数映射
     * @param key    参数名
     * @return 有值返回 true
     */
    public static boolean has(Map<String, Object> params, String key) {
        Object value = params == null ? null : params.get(key);
        if (value == null) {
            return false;
        }
        return !(value instanceof String) || !((String) value).trim().isEmpty();
    }

    private static void validateFilter(Map<String, Object> params) {
        JQuickBIInteractionSecurity.requireText(text(params.get("field")), "field", 256);
        JQuickBIInteractionSecurity.requireNullableText(text(params.get("operator")), "operator", 32);
        Object expression = params.get("expression");
        if (expression != null && !(expression instanceof JQuickExpression)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID,
                    "expression 必须实现 JQuickExpression");
        }
        JQuickBIInteractionSecurity.requireNullableText(text(params.get("expressionSource")),
                "expressionSource", 4096);
        validateScalar(params.get("value"), "value");
        Object values = params.get("values");
        if (values instanceof Collection<?>) {
            JQuickBIInteractionSecurity.requireIds((Collection<?>) values, "values");
        } else if (values != null) {
            validateScalar(values, "values");
        }
        boolean hasCondition = expression != null || has(params, "expressionSource")
                || has(params, "value") || has(params, "values");
        if (!hasCondition) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED,
                    "筛选交互缺少筛选条件");
        }
    }

    private static void validateDrill(Map<String, Object> params) {
        Object hierarchy = params.get("hierarchy");
        if (hierarchy != null && !(hierarchy instanceof JQuickHierarchy)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID,
                    "hierarchy 必须实现 JQuickHierarchy");
        }
        JQuickBIInteractionSecurity.requireNullableText(text(params.get("hierarchyName")),
                "hierarchyName", 256);
        JQuickBIInteractionSecurity.requireNullableText(text(params.get("dimension")), "dimension", 256);
        JQuickBIInteractionSecurity.requireNullableText(text(params.get("value")), "value", 1024);
        if (hierarchy == null && !has(params, "hierarchyName") && !has(params, "dimension")) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED,
                    "下钻交互缺少层级或维度");
        }
        int level = JQuickBIInteractionSecurity.parseInteger(params.get("level"), "level", 0);
        if (level < 0) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "下钻层级不能为负数");
        }
    }

    private static void validateLink(Map<String, Object> params) {
        boolean hasTarget = has(params, "targetId");
        if (hasTarget) {
            JQuickBIInteractionSecurity.requireText(text(params.get("targetId")), "targetId", 256);
        }
        Object targets = params.get("targets");
        if (targets instanceof Collection<?>) {
            JQuickBIInteractionSecurity.requireIds((Collection<?>) targets, "targets");
            hasTarget = hasTarget || !((Collection<?>) targets).isEmpty();
        } else if (targets != null) {
            JQuickBIInteractionSecurity.requireText(text(targets), "targets", 256);
            hasTarget = true;
        }
        Object links = params.get("links");
        if (links != null && !(links instanceof Map<?, ?>)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "links 必须是映射结构");
        }
        if (links instanceof Map<?, ?>) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) links).entrySet()) {
                JQuickBIInteractionSecurity.requireText(String.valueOf(entry.getKey()), "links", 256);
                Object linked = entry.getValue();
                if (linked instanceof Collection<?>) {
                    JQuickBIInteractionSecurity.requireIds((Collection<?>) linked, "links");
                } else if (linked != null) {
                    JQuickBIInteractionSecurity.requireText(String.valueOf(linked), "links", 256);
                }
            }
            hasTarget = true;
        }
        if (!hasTarget) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "联动交互缺少目标元素");
        }
    }

    private static void validateSort(Map<String, Object> params) {
        JQuickBIInteractionSecurity.requireText(text(params.get("field")), "field", 256);
        String direction = JQuickBIInteractionSecurity.requireNullableText(text(params.get("direction")),
                "direction", 16);
        if (direction != null && !"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID,
                    "排序方向只能是 asc 或 desc");
        }
    }

    private static void validatePage(Map<String, Object> params) {
        JQuickBIInteractionSecurity.parseInteger(params.get("pageNo"), "pageNo", 1);
        int pageSize = JQuickBIInteractionSecurity.parseInteger(params.get("pageSize"), "pageSize", 20);
        if (pageSize < 1) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "每页条数必须大于 0");
        }
        long total = JQuickBIInteractionSecurity.parseLong(params.get("total"), "total", 0L);
        if (total < 0) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "总记录数不能为负数");
        }
    }

    private static void validateRefresh(Map<String, Object> params) {
        String scope = JQuickBIInteractionSecurity.requireNullableText(text(params.get("scope")),
                "scope", 32);
        if (scope != null && !"all".equalsIgnoreCase(scope)
                && !"target".equalsIgnoreCase(scope)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID,
                    "刷新范围只能是 all 或 target");
        }
    }

    private static void validateEdit(JQuickInteraction interaction, Map<String, Object> params) {
        JQuickEditCommand command = interaction.getEditCommand();
        if (command == null) {
            Object carried = params.get("editCommand");
            if (carried instanceof JQuickEditCommand) {
                command = (JQuickEditCommand) carried;
            }
        }
        if (command == null) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "编辑交互缺少编辑命令");
        }
        if (command.getCommandType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "编辑命令类型不能为空");
        }
        JQuickBIInteractionSecurity.requireText(command.getCanvasId(), "canvasId", 256);
        JQuickBIInteractionSecurity.requireText(command.getElementId(), "elementId", 256);
        if (command.getCanvasVersion() > 0 && interaction.getCanvasVersion() > 0
                && command.getCanvasVersion() != interaction.getCanvasVersion()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_VERSION_CONFLICT,
                    "编辑命令版本与交互版本不一致");
        }
    }

    private static void validateScalar(Object value, String label) {
        if (value instanceof String) {
            JQuickBIInteractionSecurity.requireNullableText((String) value, label, 4096);
        }
    }

    private static String text(Object value) {
        return value instanceof String ? (String) value : null;
    }
}
