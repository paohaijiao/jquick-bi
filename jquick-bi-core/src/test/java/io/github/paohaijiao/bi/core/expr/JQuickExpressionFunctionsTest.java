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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 内置函数类的语义测试。
 */
class JQuickExpressionFunctionsTest {

    private JQuickExpressionFunctions functions;

    @BeforeEach
    void setUp() {
        functions = new JQuickExpressionFunctions();
    }

    @Test
    void should_negate_truth_when_value_is_boolean_or_number() {
        assertEquals(Boolean.FALSE, functions.not(Boolean.TRUE));
        assertEquals(Boolean.TRUE, functions.not(Integer.valueOf(0)));
        assertEquals(Boolean.FALSE, functions.not(Integer.valueOf(2)));
    }

    @Test
    void should_follow_java_parse_boolean_when_string_is_used_as_condition() {
        assertEquals(Boolean.FALSE, functions.not("true"));
        assertEquals(Boolean.TRUE, functions.not("yes"));
    }

    @Test
    void should_return_null_when_truth_value_type_is_unsupported() {
        assertNull(functions.not(new Object()));
        assertNull(functions.choose(new Object(), "yes", "no"));
    }

    @Test
    void should_select_branch_when_condition_is_boolean_or_numeric() {
        assertEquals("yes", functions.choose(Boolean.TRUE, "yes", "no"));
        assertEquals("no", functions.choose(Integer.valueOf(0), "yes", "no"));
    }

    @Test
    void should_return_absolute_value_when_number_is_negative() {
        assertEquals(0, new BigDecimal("12.30")
                .compareTo(functions.abs(new BigDecimal("-12.30"))));
    }

    @Test
    void should_return_null_when_abs_receives_non_number() {
        assertNull(functions.abs("12"));
    }

    @Test
    void should_round_half_up_when_scale_is_valid() {
        assertEquals(0, new BigDecimal("2.35")
                .compareTo(functions.round(new BigDecimal("2.345"), Integer.valueOf(2))));
    }

    @Test
    void should_return_null_when_scale_is_not_a_number() {
        assertNull(functions.round(new BigDecimal("2.345"), "2"));
    }

    @Test
    void should_return_extreme_when_all_arguments_are_numbers() {
        assertEquals(0, new BigDecimal("2.5").compareTo(functions.max(Integer.valueOf(1), new BigDecimal("2.5"), Integer.valueOf(2))));
        assertEquals(0, new BigDecimal("-3").compareTo(functions.min(Integer.valueOf(1), new BigDecimal("-3"), Integer.valueOf(2))));
    }

    @Test
    void should_return_null_when_extreme_receives_empty_or_invalid_arguments() {
        assertNull(functions.max());
        assertNull(functions.min(Integer.valueOf(1), "x"));
    }

    @Test
    void should_count_string_form_when_len_receives_null_or_number() {
        assertEquals(Integer.valueOf(4), functions.len(null));
        assertEquals(Integer.valueOf(3), functions.len(Integer.valueOf(123)));
    }

    @Test
    void should_divide_with_scale_eight_when_divisor_is_non_zero() {
        assertEquals(0, new BigDecimal("0.33333333").compareTo(functions.div(Integer.valueOf(1), Integer.valueOf(3))));
    }

    @Test
    void should_return_null_when_divisor_is_zero_or_argument_is_not_number() {
        assertNull(functions.div(Integer.valueOf(1), Integer.valueOf(0)));
        assertNull(functions.div("1", Integer.valueOf(2)));
    }
}
