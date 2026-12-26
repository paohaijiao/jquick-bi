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

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 表达式接口的默认方法契约测试。
 */
class JQuickExpressionContractTest {

    private JQuickExpressionEvaluator evaluator;

    private Map<String, Object> variables;

    @BeforeEach
    void setUp() {
        evaluator = new JQuickExpressionEvaluator();
        variables = new HashMap<String, Object>();
        variables.put("amount", 1);
    }

    @Test
    void should_report_parsed_when_source_is_not_blank() {
        assertTrue(sourceOf(" amount + 1 ").isParsed());
        assertFalse(sourceOf("   ").isParsed());
        assertFalse(sourceOf(null).isParsed());
    }

    @Test
    void should_delegate_to_source_overload_when_expression_is_used() {
        Object result = evaluator.evaluate(sourceOf("amount + 1"), variables);
        assertEquals(0, new BigDecimal("2").compareTo((BigDecimal) result));
    }

    @Test
    void should_reject_null_expression_when_expression_overload_is_used() {
        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> evaluator.evaluate((JQuickExpression) null, variables));
        assertEquals("表达式对象不能为 null", failure.getMessage());
    }


    @Test
    void should_build_source_expression_when_parsing_valid_text() {
        JQuickExpression expression = JQuickExpressions.parse("amount + 1");
        assertEquals("amount + 1", expression.getSource());
        assertTrue(expression.isParsed());
        assertInstanceOf(JQuickSourceExpression.class, expression);
        JQuickExpressions.validate("amount + 1");
    }

    @Test
    void should_reject_blank_or_incomplete_source_when_parsing() {
        assertThrows(JQuickBIException.class, () -> JQuickExpressions.parse("   "));
        assertThrows(JQuickBIException.class, () -> JQuickExpressions.parse("amount +"));
        assertThrows(JQuickBIException.class, () -> JQuickExpressions.validate(null));
    }

    private JQuickExpression sourceOf(final String source) {
        return new JQuickExpression() {
            @Override
            public String getSource() {
                return source;
            }
        };
    }
}
