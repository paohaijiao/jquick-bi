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

import com.github.paohaijiao.function.manager.JQuickMethodInvocationManager;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 表达式求值器的用户视角测试。表达式语法遵循 jquick-java 原生规则，
 * BI 内置函数通过组件 SPI 以 Builtin::NAME(...) 方式调用。
 */
class JQuickExpressionEvaluatorTest {

    private JQuickExpressionEvaluator evaluator;

    private Map<String, Object> variables;

    @BeforeEach
    void setUp() {
        evaluator = new JQuickExpressionEvaluator();
        variables = new HashMap<String, Object>();
        variables.put("amount", 4);
        variables.put("price", new BigDecimal("123.45"));
        variables.put("score", 80);
        variables.put("status", "ACTIVE");
        variables.put("zero", 0);
    }

    @Test
    void should_return_big_decimal_when_arithmetic_expression_is_valid() {
        Object result = evaluator.evaluate("${amount} * (2 + 3)", variables);
        assertInstanceOf(BigDecimal.class, result);
        assertEquals(0, new BigDecimal("20").compareTo((BigDecimal) result));
    }

    @Test
    void should_concatenate_as_string_when_plus_has_string_operand() {
        // 设计约定：遇到字符串操作数时 '+' 走字符串拼接，而不是数值相加。
        assertEquals("a1", evaluator.evaluate("\"a\" + 1", variables));
    }

    @Test
    void should_return_boolean_when_comparison_and_logical_operators_are_used() {
        // 设计约定：比较/逻辑运算符是表达式语言的一等公民，直接返回 Boolean。
        Object result = evaluator.evaluate("score >= 60 && status == \"ACTIVE\"", variables);

        assertEquals(Boolean.TRUE, result);
    }

    @Test
    void should_treat_null_equality_as_true_when_both_operands_are_null() {
        // 设计约定：沿用 Java 的 null == null 语义，便于在表达式中做空值判断。
        assertEquals(Boolean.TRUE, evaluator.evaluate("null == null", variables));
    }

    @Test
    void should_apply_boolean_negation_when_not_function_is_used() {
        // 设计约定：jquick-java 语法不提供 '!' 一元运算符，取反由 SPI 注册的 NOT 函数完成。
        assertEquals(Boolean.TRUE, evaluator.evaluate("Builtin::NOT(score > 90)", variables));
        assertEquals(Boolean.TRUE, evaluator.evaluate("Builtin::NOT(zero)", variables));
        assertEquals(Boolean.FALSE, evaluator.evaluate("Builtin::NOT(score >= 60)", variables));
    }

    @Test
    void should_round_half_up_when_round_function_is_called() {
        // 设计约定：ROUND 使用 HALF_UP，而不是 HALF_EVEN。
        Object result = evaluator.evaluate("Builtin::ROUND(${price} * 0.06, 2)", variables);

        assertInstanceOf(BigDecimal.class, result);
        assertEquals(0, new BigDecimal("7.41").compareTo((BigDecimal) result));
    }

    @Test
    void should_keep_eight_decimal_places_when_div_function_is_used() {
        // 设计约定：DIV 按 8 位小数 HALF_UP 输出，避免整除截断。
        Object result = evaluator.evaluate("Builtin::DIV(1, 3)", variables);

        assertEquals(0, new BigDecimal("0.33333333").compareTo((BigDecimal) result));
    }

    @Test
    void should_return_big_decimal_when_len_function_is_top_level() {
        // 设计约定：所有数值结果统一归一化为 BigDecimal，包括 LEN 的长度结果。
        Object result = evaluator.evaluate("Builtin::LEN(\"abc\")", variables);
        assertEquals(0, new BigDecimal("3").compareTo((BigDecimal) result));
    }

    @Test
    void should_evaluate_extreme_functions_when_registered_through_component_spi() {
        JQuickMethodInvocationManager manager = JQuickMethodInvocationManager.getInstance();
        assertTrue(manager.hasMethod("ROUND"));
        assertTrue(manager.hasMethod("ABS"));
        assertTrue(manager.hasMethod("MAX"));
        assertTrue(manager.hasMethod("MIN"));
        assertTrue(manager.hasMethod("LEN"));
        assertTrue(manager.hasMethod("DIV"));
        assertTrue(manager.hasMethod("NOT"));
        assertTrue(manager.hasMethod("CHOOSE"));

        Object max = evaluator.evaluate("Builtin::MAX(1, 2.5, 2)", variables);
        Object min = evaluator.evaluate("Builtin::MIN(1, 0 - 3, 2)", variables);
        assertEquals(0, new BigDecimal("2.5").compareTo((BigDecimal) max));
        assertEquals(0, new BigDecimal("-3").compareTo((BigDecimal) min));
    }

    @Test
    void should_register_as_highest_priority_evaluator_when_spi_is_loaded() {
        // 设计约定：表达式求值通过 SPI 扩展，本实现以 @Priority(200) 作为默认入口。
        assertInstanceOf(JQuickExpressionEvaluator.class,
                JQuickSpiRegistry.highest(JQuickEvaluator.class).orElse(null));
    }

    // ---------------- 边界与隐含约定 ----------------

    @Test
    void should_choose_branch_when_condition_is_numeric_or_boolean() {
        assertEquals("pass", evaluator.evaluate(
                "Builtin::CHOOSE(score >= 60, \"pass\", \"fail\")", variables));
        assertEquals("yes", evaluator.evaluate("Builtin::CHOOSE(1, \"yes\", \"no\")", variables));
        assertEquals("no", evaluator.evaluate("Builtin::CHOOSE(zero, \"yes\", \"no\")", variables));
    }

    @Test
    void should_accept_trailing_semicolon_when_source_has_terminator() {
        // 设计约定：配置里的表达式可能带分号，求值前剥离结尾分号。
        assertEquals("pass", evaluator.evaluate(
                "Builtin::CHOOSE(score >= 60, \"pass\", \"fail\");", variables));
    }

    @Test
    void should_not_mutate_caller_variables_when_evaluating() {
        // 设计约定：求值只使用调用方变量的副本，不得写入额外键。
        Map<String, Object> before = new HashMap<String, Object>(variables);
        evaluator.evaluate("${amount} + 1", variables);

        assertEquals(before, variables);
    }

    @Test
    void should_keep_functions_when_variable_name_collides_with_function_name() {
        // 设计约定：Builtin 函数通过组件 SPI 分派，不受调用方同名变量影响。
        variables.put("ROUND", "occupied");

        Object result = evaluator.evaluate("Builtin::ROUND(${price} * 0.06, 2)", variables);

        assertEquals(0, new BigDecimal("7.41").compareTo((BigDecimal) result));
        assertEquals("occupied", variables.get("ROUND"));
    }

    @Test
    void should_isolate_state_when_evaluator_is_shared_by_concurrent_calls() throws Exception {
        // 设计约定：evaluator 实例无状态，每次求值使用独立的执行上下文。
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Object> left = new Callable<Object>() {
                @Override
                public Object call() {
                    Map<String, Object> local = new HashMap<String, Object>();
                    local.put("v", 10);
                    return evaluator.evaluate("${v} + 1", local);
                }
            };
            Callable<Object> right = new Callable<Object>() {
                @Override
                public Object call() {
                    Map<String, Object> local = new HashMap<String, Object>();
                    local.put("v", 100);
                    return evaluator.evaluate("${v} + 1", local);
                }
            };
            Future<Object> first = pool.submit(left);
            Future<Object> second = pool.submit(right);
            assertEquals(0, new BigDecimal("11").compareTo((BigDecimal) first.get()));
            assertEquals(0, new BigDecimal("101").compareTo((BigDecimal) second.get()));
        } catch (Exception failure) {
            throw new AssertionError("并发求值失败", failure);
        } finally {
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    // ---------------- 异常分支 ----------------

    @Test
    void should_reject_blank_source_when_source_is_null_or_whitespace() {
        // 设计约定：源文本是必填参数，null 与全空白字符串等价。
        assertBiException(() -> evaluator.evaluate((String) null, variables),
                JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        assertBiException(() -> evaluator.evaluate("   ", variables),
                JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
    }

    @Test
    void should_reject_null_variable_map_when_evaluating() {
        // 设计约定：变量表允许为空 Map，但不允许为 null，避免隐式创建可变全局状态。
        assertBiException(() -> evaluator.evaluate("1 + 1", null),
                JQuickErrorCode.PARAM_REQUIRED, "表达式变量表不能为 null");
    }

    @Test
    void should_reject_division_by_zero_when_divisor_is_zero() {
        // 设计约定：除零由 SPI 函数转换为业务异常，而不是产生 Infinity。
        assertBiException(() -> evaluator.evaluate("Builtin::DIV(1, zero)", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式求值失败");
    }

    @Test
    void should_follow_java_parse_boolean_when_choose_condition_is_string() {
        // 设计约定：CHOOSE 条件沿用 Boolean.parseBoolean 字符串语义，非 "true" 字符串视为 false。
        assertEquals(0, new BigDecimal("2").compareTo(
                (BigDecimal) evaluator.evaluate("Builtin::CHOOSE(\"yes\", 1, 2)", variables)));
        assertEquals(0, new BigDecimal("1").compareTo(
                (BigDecimal) evaluator.evaluate("Builtin::CHOOSE(\"true\", 1, 2)", variables)));
    }

    @Test
    void should_reject_unknown_bare_identifier_when_variable_is_not_declared() {
        // 设计约定：裸标识符必须声明；缺少变量属于配置错误，不按 null 处理。
        assertBiException(() -> evaluator.evaluate("missing + 1", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式求值失败");
    }

    @Test
    void should_reject_unknown_function_when_name_is_not_builtin() {
        // 设计约定：组件语法仅允许 Builtin:: 分派已注册函数，未知函数名按语法错误处理。
        assertBiException(() -> evaluator.evaluate("UNKNOWN(1)", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
    }

    @Test
    void should_reject_invalid_reference_when_braces_contain_symbol() {
        // 设计约定：${} 内只接受组件词法允许的单个标识符。
        assertBiException(() -> evaluator.evaluate("${bad-name}", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
    }

    @Test
    void should_reject_unclosed_reference_when_closing_brace_is_missing() {
        // 设计约定：变量引用必须闭合，避免把残缺配置误解析成普通文本。
        assertBiException(() -> evaluator.evaluate("${amount", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
    }

    @Test
    void should_reject_unterminated_string_when_quote_is_missing() {
        // 设计约定：字符串字面量必须闭合。
        assertBiException(() -> evaluator.evaluate("\"abc", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
    }

    @Test
    void should_reject_unsupported_character_when_source_contains_symbol() {
        // 设计约定：组件词法无法识别的符号按语法错误拒绝。
        assertBiException(() -> evaluator.evaluate("1 @ 2", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
    }

    @Test
    void should_reject_incomplete_expression_when_trailing_operator_exists() {
        // 设计约定：残缺表达式不能被组件静默接受。
        assertBiException(() -> evaluator.evaluate("1 +", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
    }

    private JQuickBIException assertBiException(Executable executable,
                                                JQuickErrorCode expectedCode,
                                                String expectedDetail) {
        JQuickBIException failure = assertThrows(JQuickBIException.class, executable);
        assertEquals(expectedCode, failure.getErrorCode());
        assertTrue(failure.getDetail().contains(expectedDetail),
                "异常详情应包含: " + expectedDetail + "，实际: " + failure.getDetail());
        return failure;
    }
}
