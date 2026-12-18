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
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 表达式求值器的用户视角测试。
 *
 * <p>前置假设：表达式引擎实现已在 classpath 上注册；业务上下文不参与求值，
 * evaluator 的实例可以被并发复用。每个用例只验证一个设计约定。</p>
 */
class JQuickExpressionEvaluatorTest {

    private JQuickExpressionEvaluator evaluator;

    private Map<String, Object> variables;

    @BeforeEach
    void setUp() {
        // 前置假设：调用方传入普通 HashMap；求值器只读变量表，不得污染调用方状态。
        evaluator = new JQuickExpressionEvaluator();
        variables = new HashMap<String, Object>();
        variables.put("amount", 4);
        variables.put("price", new BigDecimal("123.45"));
        variables.put("score", 80);
        variables.put("status", "ACTIVE");
        variables.put("zero", 0);
    }

    // ---------------- 正向主流程 ----------------

    @Test
    void should_return_big_decimal_when_arithmetic_expression_is_valid() {
        // 设计约定：数值结果统一为 BigDecimal，避免二进制浮点误差进入 BI 计算链路。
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
    void should_apply_boolean_negation_when_unary_not_is_used() {
        // 设计约定：'!' 后不跟 '=' 时按一元取反处理，数值 0 视为 false。
        assertEquals(Boolean.TRUE, evaluator.evaluate("!(score > 90)", variables));
        assertEquals(Boolean.TRUE, evaluator.evaluate("!zero", variables));
    }

    @Test
    void should_round_half_up_when_round_function_is_called() {
        // 设计约定：ROUND 使用 HALF_UP，而不是 HALF_EVEN。
        Object result = evaluator.evaluate("ROUND(${price} * 0.06, 2)", variables);

        assertInstanceOf(BigDecimal.class, result);
        assertEquals(0, new BigDecimal("7.41").compareTo((BigDecimal) result));
    }

    @Test
    void should_keep_eight_decimal_places_when_division_is_used() {
        // 设计约定：'/' 被翻译为 div 函数，按 8 位小数 HALF_UP 输出。
        Object result = evaluator.evaluate("1 / 3", variables);

        assertEquals(0, new BigDecimal("0.33333333").compareTo((BigDecimal) result));
    }

    @Test
    void should_return_integer_when_len_function_is_top_level() {
        // 设计约定：LEN 是唯一不做 BigDecimal 归一化的内置函数，直接返回长度整数。
        assertEquals(Integer.valueOf(3), evaluator.evaluate("LEN(\"abc\")", variables));
    }

    @Test
    void should_evaluate_function_names_case_insensitively_when_builtin_is_used() {
        // 设计约定：内置函数名大小写不敏感，便于兼容历史配置中的大小写混用。
        Object result = evaluator.evaluate("abs(0 - 5)", variables);

        assertEquals(0, new BigDecimal("5").compareTo((BigDecimal) result));
    }

    @Test
    void should_register_as_highest_priority_evaluator_when_spi_is_loaded() {
        // 设计约定：表达式求值通过 SPI 扩展，本实现以 @Priority(200) 作为默认入口。
        assertInstanceOf(JQuickExpressionEvaluator.class,
                JQuickSpiRegistry.highest(JQuickEvaluator.class).orElse(null));
    }

    // ---------------- 边界与隐含约定 ----------------

    @Test
    void should_short_circuit_if_when_unselected_branch_is_invalid() {
        // 设计约定：顶层 IF 分支惰性求值；未选中的分支即使引用不存在的变量也不能报错。
        assertEquals("pass", evaluator.evaluate(
                "IF(score >= 60, \"pass\", ${missing.value})", variables));
    }

    @Test
    void should_accept_trailing_semicolon_when_source_is_top_level_if() {
        // 设计约定：配置里的表达式可能带分号，顶层 IF 判定会先剥离结尾分号。
        assertEquals("pass", evaluator.evaluate(
                "IF(score >= 60, \"pass\", \"fail\");", variables));
    }

    @Test
    void should_accept_numeric_condition_when_if_condition_is_zero_or_non_zero() {
        // 设计约定：IF 条件允许多态输入，非 0 数值等价于 true，0 等价于 false。
        assertEquals("yes", evaluator.evaluate("IF(1, \"yes\", \"no\")", variables));
        assertEquals("no", evaluator.evaluate("IF(zero, \"yes\", \"no\")", variables));
    }

    @Test
    void should_resolve_nested_reference_to_null_when_path_is_missing() {
        // 设计约定：${a.b} 采用宽松解析，路径不存在时返回 null，而不是抛异常。
        assertNull(evaluator.evaluate("${missing.value}", variables));
    }

    @Test
    void should_not_mutate_caller_variables_when_references_are_rewritten() {
        // 设计约定：引擎别名与引用别名只存在于内部执行上下文，不得写入调用方 Map。
        evaluator.evaluate("${amount} + 1", variables);

        assertFalse(variables.containsKey("_biV0"));
        assertFalse(variables.containsKey("__biExprFunctions"));
    }

    @Test
    void should_keep_functions_when_variable_name_collides_with_internal_alias() {
        // 设计约定：若调用方占用 __biExprFunctions，求值器自动换用带下划线的别名。
        variables.put("__biExprFunctions", "occupied");

        Object result = evaluator.evaluate("ABS(0 - 5)", variables);

        assertEquals(0, new BigDecimal("5").compareTo((BigDecimal) result));
        assertEquals("occupied", variables.get("__biExprFunctions"));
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
        // 设计约定：除零返回 null 后被求值器转换为业务异常，而不是产生 Infinity。
        assertBiException(() -> evaluator.evaluate("1 / zero", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式求值失败");
    }

    @Test
    void should_reject_string_condition_when_if_condition_is_not_boolean_or_number() {
        // 设计约定：IF 条件只接受 Boolean/Number；字符串 "true" 不会被隐式转换。
        assertBiException(() -> evaluator.evaluate("IF(\"yes\", 1, 2)", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式条件需要布尔结果");
    }

    @Test
    void should_reject_unknown_bare_identifier_when_variable_is_not_declared() {
        // 设计约定：裸标识符必须声明；缺少变量属于配置错误，不按 null 处理。
        assertBiException(() -> evaluator.evaluate("missing + 1", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式变量不存在: missing");
    }

    @Test
    void should_reject_unknown_function_when_name_is_not_builtin() {
        // 设计约定：未识别的函数名按未知标识符处理，避免静默调用外部方法。
        assertBiException(() -> evaluator.evaluate("UNKNOWN(1)", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式变量不存在: UNKNOWN");
    }

    @Test
    void should_reject_invalid_reference_when_braces_contain_symbol() {
        // 设计约定：${} 内只接受字母/下划线开头的标识符与点号路径。
        assertBiException(() -> evaluator.evaluate("${bad-name}", variables),
                JQuickErrorCode.PARAM_INVALID, "变量引用名称非法");
    }

    @Test
    void should_reject_unclosed_reference_when_closing_brace_is_missing() {
        // 设计约定：变量引用必须闭合，避免把残缺配置误解析成普通文本。
        assertBiException(() -> evaluator.evaluate("${amount", variables),
                JQuickErrorCode.PARAM_INVALID, "变量引用缺少结束符");
    }

    @Test
    void should_reject_unterminated_string_when_quote_is_missing() {
        // 设计约定：字符串字面量必须闭合，转义字符由引擎原样透传。
        assertBiException(() -> evaluator.evaluate("\"abc", variables),
                JQuickErrorCode.PARAM_INVALID, "字符串字面量缺少结束引号");
    }

    @Test
    void should_reject_unsupported_character_when_source_contains_symbol() {
        // 设计约定：表达式语言只开放白名单字符，未知符号立即失败。
        assertBiException(() -> evaluator.evaluate("1 @ 2", variables),
                JQuickErrorCode.PARAM_INVALID, "表达式出现无法识别的字符: @");
    }

    @Test
    void should_reject_incomplete_expression_when_trailing_operator_exists() {
        // 设计约定：残缺表达式不能被执行引擎静默接受。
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
