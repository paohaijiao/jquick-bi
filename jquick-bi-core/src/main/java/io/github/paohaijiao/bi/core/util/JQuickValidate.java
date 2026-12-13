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
package io.github.paohaijiao.bi.core.util;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 参数校验工具。所有校验失败统一转译为参数类业务异常。
 *
 * <p>线程安全：全部为静态方法，内部不持有可变状态。</p>
 */
public final class JQuickValidate {

    private JQuickValidate() {
    }

    /**
     * 校验对象非空。
     *
     * @param value 待校验对象
     * @param name  参数名称
     * @throws JQuickBIException 对象为 null
     */
    public static void notNull(Object value, String name) {
        if (value == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "参数不能为 null: " + name);
        }
    }

    /**
     * 校验字符串非空白。
     *
     * @param value 待校验字符串
     * @param name  参数名称
     * @throws JQuickBIException 字符串为 null 或空白
     */
    public static void notBlank(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "参数不能为空: " + name);
        }
    }

    /**
     * 校验条件成立。
     *
     * @param condition 校验条件
     * @param message   失败描述
     * @throws JQuickBIException 条件不成立
     */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, message);
        }
    }

    /**
     * 校验整数落在指定闭区间。
     *
     * @param value 待校验数值
     * @param min   下界
     * @param max   上界
     * @param name  参数名称
     * @throws JQuickBIException 数值越界
     */
    public static void inRange(int value, int min, int max, String name) {
        if (value < min || value > max) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID,
                    "参数 " + name + " 超出范围 [" + min + ", " + max + "]: " + value);
        }
    }

    /**
     * 校验集合非空。
     *
     * @param values 待校验集合
     * @param name   参数名称
     * @throws JQuickBIException 集合为 null 或空
     */
    public static void notEmpty(Collection<?> values, String name) {
        if (values == null || values.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "集合不能为空: " + name);
        }
    }

    /**
     * 校验集合中不存在重复元素。
     *
     * @param values 待校验集合
     * @param name   参数名称
     * @throws JQuickBIException 集合中存在重复元素
     */
    public static void noDuplicates(Collection<String> values, String name) {
        if (values == null) {
            return;
        }
        Set<String> seen = new HashSet<String>();
        for (String value : values) {
            if (!seen.add(value)) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "参数 " + name + " 存在重复值: " + value);
            }
        }
    }

    /**
     * 校验标识由字母、数字、下划线、冒号与短横线组成。
     *
     * @param value 待校验标识
     * @param name  参数名称
     * @throws JQuickBIException 标识为空或包含非法字符
     */
    public static void identifier(String value, String name) {
        notBlank(value, name);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean valid = Character.isLetterOrDigit(c) || c == '_' || c == ':' || c == '-';
            if (!valid) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "参数 " + name + " 含非法字符: " + c);
            }
        }
    }
}
