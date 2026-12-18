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

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 表达式内置函数实现。方法供表达式求值时调用，不直接向业务代码暴露。
 *
 * <p>线程安全：实例无状态，可安全共享。</p>
 */
public final class JQuickExpressionFunctions {

    /**
     * 创建内置函数实例。
     */
    public JQuickExpressionFunctions() {
    }

    /**
     * 对布尔语义值取反。无法识别的取值返回 null，由调用方转换为业务异常。
     *
     * @param value 待取反的值
     * @return 取反结果，或 null
     */
    public Boolean not(Object value) {
        Boolean truth = truth(value);
        return truth == null ? null : Boolean.valueOf(!truth.booleanValue());
    }

    /**
     * 按条件选择分支。条件语义无法识别时返回 null。
     *
     * @param condition 条件值
     * @param whenTrue  条件为真时的值
     * @param whenFalse 条件为假时的值
     * @return 选中的分支值，或 null
     */
    public Object choose(Object condition, Object whenTrue, Object whenFalse) {
        Boolean truth = truth(condition);
        if (truth == null) {
            return null;
        }
        return truth.booleanValue() ? whenTrue : whenFalse;
    }

    /**
     * 返回数值绝对值。
     *
     * @param value 数值
     * @return 绝对值，参数非法时返回 null
     */
    public BigDecimal abs(Object value) {
        BigDecimal number = number(value);
        return number == null ? null : number.abs();
    }

    /**
     * 按指定小数位四舍五入。
     *
     * @param value 数值
     * @param scale 小数位数
     * @return 舍入结果，参数非法时返回 null
     */
    public BigDecimal round(Object value, Object scale) {
        BigDecimal number = number(value);
        BigDecimal digits = number(scale);
        if (number == null || digits == null) {
            return null;
        }
        try {
            return number.setScale(digits.intValue(), RoundingMode.HALF_UP);
        } catch (ArithmeticException failure) {
            return null;
        }
    }

    /**
     * 返回参数最大值。
     *
     * @param values 数值参数
     * @return 最大值，参数非法时返回 null
     */
    public BigDecimal max(Object... values) {
        return extreme(values, true);
    }

    /**
     * 返回参数最小值。
     *
     * @param values 数值参数
     * @return 最小值，参数非法时返回 null
     */
    public BigDecimal min(Object... values) {
        return extreme(values, false);
    }

    /**
     * 返回字符串长度。
     *
     * @param value 任意值
     * @return 字符串长度
     */
    public Integer len(Object value) {
        return Integer.valueOf(String.valueOf(value).length());
    }

    /**
     * 计算两个操作数的商。除数为零时返回 null，由求值方转换为业务异常。
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @return 商，或 null
     */
    public BigDecimal div(Object dividend, Object divisor) {
        BigDecimal left = number(dividend);
        BigDecimal right = number(divisor);
        if (left == null || right == null || BigDecimal.ZERO.compareTo(right) == 0) {
            return null;
        }
        return left.divide(right, 8, RoundingMode.HALF_UP);
    }

    private BigDecimal extreme(Object[] values, boolean maximum) {
        if (values == null || values.length == 0) {
            return null;
        }
        BigDecimal result = null;
        for (Object value : values) {
            BigDecimal candidate = number(value);
            if (candidate == null) {
                return null;
            }
            if (result == null) {
                result = candidate;
            } else {
                result = maximum ? result.max(candidate) : result.min(candidate);
            }
        }
        return result;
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

    private Boolean truth(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof Number) {
            BigDecimal number = number(value);
            return number == null ? null : Boolean.valueOf(number.compareTo(BigDecimal.ZERO) != 0);
        }
        if (value instanceof String) {
            return Boolean.valueOf(Boolean.parseBoolean((String) value));
        }
        return null;
    }
}
