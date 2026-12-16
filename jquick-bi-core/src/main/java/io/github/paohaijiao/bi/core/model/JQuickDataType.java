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
package io.github.paohaijiao.bi.core.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 跨模块统一的数据类型。查询层按 {@link #getTypeName()} 映射目标字段类型。
 *
 * <p>线程安全：枚举常量不可变。</p>
 */
public enum JQuickDataType {

    STRING("string"),

    INTEGER("integer"),

    LONG("long"),

    DECIMAL("decimal"),

    DOUBLE("double"),

    BOOLEAN("boolean"),

    DATE("date"),

    DATETIME("datetime"),

    TIME("time"),

    OBJECT("object");

    private final String typeName;

    JQuickDataType(String typeName) {
        this.typeName = typeName;
    }

    /**
     * 按名称解析数据类型，兼容常见别名且忽略大小写。
     *
     * @param name 类型名称或别名
     * @return 数据类型
     * @throws JQuickBIException name 为空或不受支持
     */
    public static JQuickDataType resolve(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据类型名称不能为空");
        }
        String key = name.trim().toLowerCase();
        if ("text".equals(key) || "varchar".equals(key) || "char".equals(key) || "str".equals(key)) {
            return STRING;
        }
        if ("int".equals(key) || "number".equals(key)) {
            return INTEGER;
        }
        if ("float".equals(key)) {
            return DOUBLE;
        }
        if ("timestamp".equals(key) || "datetime".equals(key)) {
            return DATETIME;
        }
        if ("bool".equals(key)) {
            return BOOLEAN;
        }
        for (JQuickDataType type : values()) {
            if (type.typeName.equals(key) || type.name().equalsIgnoreCase(key)) {
                return type;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "不支持的数据类型: " + name);
    }

    /**
     * 返回稳定的类型名称，供查询与连接器映射使用。
     *
     * @return 类型名称
     */
    public String getTypeName() {
        return typeName;
    }
}
