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
package io.github.paohaijiao.bi.core.expr;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 将表达式语法树转换为可执行的脚本片段。
 *
 * <p>线程安全：每次求值创建独立实例，不共享可变状态。</p>
 */
final class JQuickExpressionScriptBuilder {

    private static final Set<String> BINARY_OPERATORS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("+", "-", "*", "/", ">", ">=", "<", "<=", "==", "!=", "&&", "||")));

    private static final Set<String> FUNCTIONS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("IF", "ABS", "ROUND", "MAX", "MIN", "LEN")));

    private final Map<String, Object> sourceVariables;

    private final Map<String, Object> engineVariables = new LinkedHashMap<String, Object>();

    private final String functionAlias;

    private int aliasSequence;

    private JQuickExpressionScriptBuilder(Map<String, Object> sourceVariables) {
        this.sourceVariables = sourceVariables;
        String candidate = "__biExprFunctions";
        while (this.sourceVariables.containsKey(candidate)) {
            candidate = candidate + "_";
        }
        this.functionAlias = candidate;
        this.engineVariables.put(candidate, new JQuickExpressionFunctions());
    }

    static JQuickExpressionScriptBuilder create(Map<String, Object> sourceVariables) {
        return new JQuickExpressionScriptBuilder(sourceVariables);
    }

    Map<String, Object> getEngineVariables() {
        return new LinkedHashMap<String, Object>(engineVariables);
    }

    String build(JQuickExpressionNode node) {
        if (node == null) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式节点不能为 null");
        }
        JQuickExpressionNodeType type = node.getNodeType();
        if (type == null) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式节点类型缺失");
        }
        switch (type) {
            case LITERAL:
                return literal(node);
            case VARIABLE:
                return reference(referenceName(node));
            case FIELD:
                return reference(node.getValue());
            case GROUP:
                return group(node);
            case OPERATOR:
                return operator(node);
            case FUNCTION:
                return function(node);
            default:
                throw error(JQuickErrorCode.PARAM_INVALID, "不支持的表达式节点: " + type);
        }
    }

    private String referenceName(JQuickExpressionNode node) {
        Object reference = node.getAttributes().get("reference");
        if (reference == null) {
            throw error(JQuickErrorCode.PARAM_INVALID, "变量节点缺少引用名称");
        }
        return String.valueOf(reference);
    }

    private String reference(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式引用名称不能为空");
        }
        Object value = resolve(name);
        if (value == null) {
            return "null";
        }
        String alias = "_biV" + aliasSequence++;
        while (sourceVariables.containsKey(alias) || engineVariables.containsKey(alias)) {
            alias = "_biV" + aliasSequence++;
        }
        engineVariables.put(alias, value);
        return alias;
    }

    private Object resolve(String name) {
        if (sourceVariables.containsKey(name)) {
            return sourceVariables.get(name);
        }
        if (name.indexOf('.') >= 0) {
            Object current = sourceVariables;
            for (String part : name.split("\\.")) {
                if (!(current instanceof Map)) {
                    current = null;
                    break;
                }
                Map<?, ?> map = (Map<?, ?>) current;
                if (!map.containsKey(part)) {
                    current = null;
                    break;
                }
                current = map.get(part);
            }
            if (current != null) {
                return current;
            }
        }
        throw error(JQuickErrorCode.PARAM_INVALID, "表达式变量不存在: " + name);
    }

    private String literal(JQuickExpressionNode node) {
        String kind = String.valueOf(node.getAttributes().get("kind"));
        String value = node.getValue();
        if ("string".equals(kind)) {
            return quote(value == null ? "" : value);
        }
        if ("boolean".equals(kind)) {
            return Boolean.parseBoolean(value) ? "true" : "false";
        }
        if ("null".equals(kind)) {
            return "null";
        }
        if (value == null || value.trim().isEmpty()) {
            throw error(JQuickErrorCode.PARAM_INVALID, "数值字面量为空");
        }
        try {
            new BigDecimal(value);
        } catch (NumberFormatException failure) {
            throw error(JQuickErrorCode.PARAM_INVALID, "数值字面量非法: " + value);
        }
        return value;
    }

    private String quote(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2);
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '\\':
                    out.append("\\\\");
                    break;
                case '"':
                    out.append("\\\"");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    out.append(ch);
                    break;
            }
        }
        out.append('"');
        return out.toString();
    }

    private String group(JQuickExpressionNode node) {
        List<JQuickExpressionNode> children = node.getChildren();
        if (children.size() != 1) {
            throw error(JQuickErrorCode.PARAM_INVALID, "分组节点必须包含一个子节点");
        }
        return "(" + build(children.get(0)) + ")";
    }

    private String operator(JQuickExpressionNode node) {
        String symbol = node.getValue();
        List<JQuickExpressionNode> children = node.getChildren();
        if ("!".equals(symbol)) {
            if (children.size() != 1) {
                throw error(JQuickErrorCode.PARAM_INVALID, "取反运算符必须包含一个操作数");
            }
            return functionAlias + ".not(" + build(children.get(0)) + ")";
        }
        if ("-".equals(symbol) && children.size() == 1) {
            return "(-" + build(children.get(0)) + ")";
        }
        if (!BINARY_OPERATORS.contains(symbol)) {
            throw error(JQuickErrorCode.PARAM_INVALID, "运算符不支持: " + symbol);
        }
        if (children.size() != 2) {
            throw error(JQuickErrorCode.PARAM_INVALID, "二元运算符必须包含两个操作数: " + symbol);
        }
        return "(" + build(children.get(0)) + " " + symbol + " " + build(children.get(1)) + ")";
    }

    private String function(JQuickExpressionNode node) {
        String name = node.getValue() == null ? "" : node.getValue().toUpperCase();
        if (!FUNCTIONS.contains(name)) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式函数不支持: " + name);
        }
        List<JQuickExpressionNode> children = node.getChildren();
        if ("IF".equals(name)) {
            requireArgumentCount(name, children, 3);
            return functionAlias + ".choose(" + arguments(children) + ")";
        }
        if ("ABS".equals(name) || "LEN".equals(name)) {
            requireArgumentCount(name, children, 1);
        } else if ("ROUND".equals(name)) {
            requireArgumentCount(name, children, 2);
        } else if (children.isEmpty()) {
            throw error(JQuickErrorCode.PARAM_INVALID, name + " 函数至少需要一个参数");
        }
        String method = "IF".equals(name) ? "choose" : name.toLowerCase();
        return functionAlias + "." + method + "(" + arguments(children) + ")";
    }

    private String arguments(List<JQuickExpressionNode> children) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < children.size(); i++) {
            if (i > 0) {
                out.append(", ");
            }
            out.append(build(children.get(i)));
        }
        return out.toString();
    }

    private void requireArgumentCount(String name, List<JQuickExpressionNode> children, int expected) {
        if (children.size() != expected) {
            throw error(JQuickErrorCode.PARAM_INVALID, name + " 函数需要 " + expected + " 个参数");
        }
    }

    private JQuickBIException error(JQuickErrorCode code, String message) {
        return JQuickBIException.of(code, message);
    }
}
