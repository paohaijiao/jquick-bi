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
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickExpressionEvaluatorTest {

    private final JQuickExpressionEvaluator evaluator = new JQuickExpressionEvaluator();

    @Test
    void arithmeticExpressionsAreEvaluatedAsBigDecimal() {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("amount", 4);

        JQuickExpression expression = expression(
                op("*", variable("amount"), group(op("+", number("2"), number("3")))));
        Object result = evaluator.evaluate(expression, variables);
        assertInstanceOf(BigDecimal.class, result);
        assertEquals(0, new BigDecimal("20").compareTo((BigDecimal) result));

        assertEquals("a1", evaluator.evaluate(
                expression(op("+", string("a"), number("1"))), variables));
    }

    @Test
    void comparisonAndLogicalOperatorsAreEvaluated() {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("score", 80);
        variables.put("status", "ACTIVE");

        JQuickExpression conjunction = expression(op("&&",
                op(">=", field("score"), number("60")),
                op("==", field("status"), string("ACTIVE"))));
        assertTrue((Boolean) evaluator.evaluate(conjunction, variables));

        JQuickExpression negation = expression(op("!", op(">", field("score"), number("90"))));
        assertTrue((Boolean) evaluator.evaluate(negation, variables));

        JQuickExpression nullEquality = expression(op("==", nullLiteral(), nullLiteral()));
        assertTrue((Boolean) evaluator.evaluate(nullEquality, variables));
        assertFalse((Boolean) evaluator.evaluate(
                expression(op("!=", nullLiteral(), nullLiteral())), variables));
    }

    @Test
    void builtInFunctionsAreEvaluated() {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("price", new BigDecimal("123.45"));
        variables.put("score", 80);

        Object rounded = evaluator.evaluate(expression(
                function("ROUND", op("*", variable("price"), number("0.06")), number("2"))), variables);
        assertInstanceOf(BigDecimal.class, rounded);
        assertEquals(0, new BigDecimal("7.41").compareTo((BigDecimal) rounded));

        assertEquals("pass", evaluator.evaluate(expression(
                function("IF", op(">=", field("score"), number("60")),
                        string("pass"), string("fail"))), variables));

        Object absolute = evaluator.evaluate(expression(function("ABS", op("-", number("3")))), variables);
        assertEquals(0, new BigDecimal("3").compareTo((BigDecimal) absolute));

        Object maximum = evaluator.evaluate(expression(function("MAX", number("1"), number("3"), number("2"))), variables);
        assertEquals(0, new BigDecimal("3").compareTo((BigDecimal) maximum));

        Object minimum = evaluator.evaluate(expression(function("MIN", number("1"), number("3"), number("2"))), variables);
        assertEquals(0, new BigDecimal("1").compareTo((BigDecimal) minimum));

        assertEquals(Integer.valueOf(3), evaluator.evaluate(expression(function("LEN", string("abc"))), variables));
    }

    @Test
    void conditionalFunctionDoesNotEvaluateUnselectedBranch() {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("score", 80);

        JQuickExpression expression = expression(function("IF",
                op(">=", field("score"), number("60")),
                string("pass"),
                variable("missing.value")));
        assertEquals("pass", evaluator.evaluate(expression, variables));
    }

    @Test
    void divisionByZeroIsRejected() {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("zero", 0);
        assertThrows(JQuickBIException.class,
                () -> evaluator.evaluate(expression(op("/", number("1"), number("0"))), variables));
        assertThrows(JQuickBIException.class,
                () -> evaluator.evaluate(expression(op("/", number("1"), variable("zero"))), variables));
    }

    @Test
    void invalidExpressionsAreRejected() {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("value", 1);
        assertThrows(JQuickBIException.class,
                () -> evaluator.evaluate(expression(function("UNKNOWN", number("1"))), variables));
        assertThrows(JQuickBIException.class,
                () -> evaluator.evaluate(expression(op("%", number("1"), number("2"))), variables));
        assertThrows(JQuickBIException.class,
                () -> evaluator.evaluate(expression(op("+", variable("missing"), number("1"))), variables));
        assertThrows(JQuickBIException.class,
                () -> evaluator.evaluate(new TestExpression("1 + 1", null), variables));
    }

    @Test
    void evaluatorIsRegisteredBySpi() {
        assertInstanceOf(JQuickExpressionEvaluator.class,
                JQuickSpiRegistry.highest(JQuickEvaluator.class).orElse(null));
    }

    private static JQuickExpression expression(JQuickExpressionNode root) {
        return new TestExpression("test", root);
    }

    private static TestNode number(String value) {
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("kind", "number");
        return new TestNode(JQuickExpressionNodeType.LITERAL, value,
                Collections.<JQuickExpressionNode>emptyList(), attributes);
    }

    private static TestNode string(String value) {
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("kind", "string");
        return new TestNode(JQuickExpressionNodeType.LITERAL, value,
                Collections.<JQuickExpressionNode>emptyList(), attributes);
    }

    private static TestNode nullLiteral() {
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("kind", "null");
        return new TestNode(JQuickExpressionNodeType.LITERAL, "null",
                Collections.<JQuickExpressionNode>emptyList(), attributes);
    }

    private static TestNode variable(String reference) {
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("reference", reference);
        return new TestNode(JQuickExpressionNodeType.VARIABLE, reference,
                Collections.<JQuickExpressionNode>emptyList(), attributes);
    }

    private static TestNode field(String name) {
        return new TestNode(JQuickExpressionNodeType.FIELD, name);
    }

    private static TestNode op(String symbol, JQuickExpressionNode... children) {
        return new TestNode(JQuickExpressionNodeType.OPERATOR, symbol, Arrays.asList(children));
    }

    private static TestNode group(JQuickExpressionNode child) {
        return new TestNode(JQuickExpressionNodeType.GROUP, "()", Collections.singletonList(child));
    }

    private static TestNode function(String name, JQuickExpressionNode... children) {
        return new TestNode(JQuickExpressionNodeType.FUNCTION, name.toUpperCase(), Arrays.asList(children));
    }

    private static final class TestExpression implements JQuickExpression {

        private final String source;

        private final JQuickExpressionNode root;

        private TestExpression(String source, JQuickExpressionNode root) {
            this.source = source;
            this.root = root;
        }

        @Override
        public String getSource() {
            return source;
        }

        @Override
        public JQuickExpressionNode getRoot() {
            return root;
        }
    }

    private static final class TestNode implements JQuickExpressionNode {

        private final JQuickExpressionNodeType nodeType;

        private final String value;

        private final List<JQuickExpressionNode> children;

        private final Map<String, Object> attributes;

        private TestNode(JQuickExpressionNodeType nodeType, String value) {
            this(nodeType, value, Collections.<JQuickExpressionNode>emptyList(),
                    Collections.<String, Object>emptyMap());
        }

        private TestNode(JQuickExpressionNodeType nodeType, String value,
                         List<JQuickExpressionNode> children) {
            this(nodeType, value, children, Collections.<String, Object>emptyMap());
        }

        private TestNode(JQuickExpressionNodeType nodeType, String value,
                         List<JQuickExpressionNode> children, Map<String, Object> attributes) {
            this.nodeType = nodeType;
            this.value = value;
            this.children = Collections.unmodifiableList(children);
            this.attributes = Collections.unmodifiableMap(new LinkedHashMap<String, Object>(attributes));
        }

        @Override
        public JQuickExpressionNodeType getNodeType() {
            return nodeType;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public List<JQuickExpressionNode> getChildren() {
            return children;
        }

        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }
    }
}
