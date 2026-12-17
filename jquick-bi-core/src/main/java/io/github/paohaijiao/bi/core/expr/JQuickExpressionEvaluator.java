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

import com.github.paohaijiao.spi.anno.Priority;
import com.github.paohaijiao.xml.JQuickJava;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 核心表达式求值实现。语法树由解析器提供，本实现负责将其转换为脚本并求值。
 *
 * <p>线程安全：每次求值创建独立的执行器与变量映射，实例本身无状态。</p>
 */
@Priority(200)
public class JQuickExpressionEvaluator implements JQuickEvaluator {

    @Override
    public Object evaluate(JQuickExpression expression, Map<String, Object> variables, JQuickBIContext context) {
        if (expression == null) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式不能为 null");
        }
        if (variables == null) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "变量映射不能为 null");
        }
        if (!expression.isParsed() || expression.getRoot() == null) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式尚未解析: " + expression.getSource());
        }
        return evaluateNode(expression.getRoot(), variables);
    }

    private Object evaluateNode(JQuickExpressionNode node, Map<String, Object> variables) {
        if (isConditional(node)) {
            return evaluateConditional(node, variables);
        }
        guardDivision(node, variables);
        JQuickExpressionScriptBuilder builder = JQuickExpressionScriptBuilder.create(variables);
        String script = "return " + builder.build(node) + ";";
        Object value = JQuickJava.create().variables(builder.getEngineVariables()).execute(script);
        return normalize(value, node);
    }

    private boolean isConditional(JQuickExpressionNode node) {
        return node.getNodeType() == JQuickExpressionNodeType.FUNCTION
                && "IF".equalsIgnoreCase(node.getValue());
    }

    private Object evaluateConditional(JQuickExpressionNode node, Map<String, Object> variables) {
        List<JQuickExpressionNode> children = node.getChildren();
        if (children.size() != 3) {
            throw error(JQuickErrorCode.PARAM_INVALID, "IF 函数需要三个参数");
        }
        Object condition = evaluateNode(children.get(0), variables);
        boolean selected = truth(condition);
        return evaluateNode(children.get(selected ? 1 : 2), variables);
    }

    private void guardDivision(JQuickExpressionNode node, Map<String, Object> variables) {
        if (node.getNodeType() != JQuickExpressionNodeType.OPERATOR || !"/".equals(node.getValue())) {
            return;
        }
        List<JQuickExpressionNode> children = node.getChildren();
        if (children.size() != 2) {
            throw error(JQuickErrorCode.PARAM_INVALID, "除法运算符必须包含两个操作数");
        }
        Object divisor = evaluateNode(children.get(1), variables);
        BigDecimal number = number(divisor);
        if (number == null) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式除数非法");
        }
        if (BigDecimal.ZERO.compareTo(number) == 0) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式除数为零");
        }
    }

    private Object normalize(Object value, JQuickExpressionNode node) {
        if (node.getNodeType() == JQuickExpressionNodeType.LITERAL) {
            if ("null".equals(String.valueOf(node.getAttributes().get("kind")))) {
                return null;
            }
            if ("number".equals(String.valueOf(node.getAttributes().get("kind")))) {
                return requireNumber(value, node);
            }
            return value;
        }
        if (node.getNodeType() == JQuickExpressionNodeType.VARIABLE
                || node.getNodeType() == JQuickExpressionNodeType.FIELD) {
            return value;
        }
        if (node.getNodeType() == JQuickExpressionNodeType.GROUP) {
            List<JQuickExpressionNode> children = node.getChildren();
            if (children.size() != 1) {
                throw error(JQuickErrorCode.PARAM_INVALID, "分组节点必须包含一个子节点");
            }
            return normalize(value, children.get(0));
        }
        if (node.getNodeType() == JQuickExpressionNodeType.FUNCTION) {
            String name = node.getValue() == null ? "" : node.getValue().toUpperCase();
            if ("ABS".equals(name) || "ROUND".equals(name) || "MAX".equals(name) || "MIN".equals(name)) {
                return requireNumber(value, node);
            }
            if ("LEN".equals(name)) {
                return requireInteger(value, node);
            }
            return value;
        }
        if (node.getNodeType() == JQuickExpressionNodeType.OPERATOR) {
            String symbol = node.getValue();
            if ("+".equals(symbol) || "-".equals(symbol) || "*".equals(symbol) || "/".equals(symbol)) {
                return value instanceof Number ? requireNumber(value, node) : value;
            }
            return value;
        }
        return value;
    }

    private BigDecimal requireNumber(Object value, JQuickExpressionNode node) {
        BigDecimal number = number(value);
        if (number == null) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式求值结果非法: " + describe(node));
        }
        return number;
    }

    private Integer requireInteger(Object value, JQuickExpressionNode node) {
        if (!(value instanceof Number)) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式求值结果非法: " + describe(node));
        }
        return Integer.valueOf(((Number) value).intValue());
    }

    private BigDecimal number(Object value) {
        if (!(value instanceof Number)) {
            return null;
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException failure) {
            return null;
        }
    }

    private boolean truth(Object value) {
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (value instanceof Number) {
            BigDecimal number = number(value);
            if (number == null) {
                throw error(JQuickErrorCode.PARAM_INVALID, "表达式需要布尔操作数");
            }
            return number.compareTo(BigDecimal.ZERO) != 0;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        throw error(JQuickErrorCode.PARAM_INVALID, "表达式需要布尔操作数");
    }

    private String describe(JQuickExpressionNode node) {
        return node.getValue() == null ? node.getNodeType().name() : node.getValue();
    }

    private JQuickBIException error(JQuickErrorCode code, String message) {
        return JQuickBIException.of(code, message);
    }
}
