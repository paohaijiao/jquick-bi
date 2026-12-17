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
import lombok.Data;
/**
 * 字段元数据。语义层、查询层、画布绑定与图表渲染共用该描述。
 *
 * <p>线程安全：实例字段可变，发布到共享集合前由调用方完成构造；字段值本身为不可变标量。</p>
 */
@Data
public class JQuickFieldMeta {

    private String name;

    private String label;

    private JQuickDataType dataType;

    private boolean nullable;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickFieldMeta() {
    }

    /**
     * 构造字段元数据。
     *
     */
    public JQuickFieldMeta(String name, String label, JQuickDataType dataType, boolean nullable) {
        setName(name);
        this.label = label;
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段数据类型不能为 null");
        }
        this.dataType = dataType;
        this.nullable = nullable;
    }

    private static boolean equal(Object left, Object right) {
        return left == null ? right == null : left.equals(right);
    }

    /**
     * 设置字段标识。
     *
     * @param name 字段标识，不可为空
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段标识不能为空");
        }
        this.name = name;
    }

    /**
     * 设置数据类型。
     *
     * @param dataType 数据类型，不可为 null
     */
    public void setDataType(JQuickDataType dataType) {
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "字段数据类型不能为 null");
        }
        this.dataType = dataType;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JQuickFieldMeta)) {
            return false;
        }
        JQuickFieldMeta that = (JQuickFieldMeta) other;
        return nullable == that.nullable
                && equal(name, that.name)
                && equal(label, that.label)
                && dataType == that.dataType;
    }

    @Override
    public int hashCode() {
        int result = name == null ? 0 : name.hashCode();
        result = 31 * result + (label == null ? 0 : label.hashCode());
        result = 31 * result + (dataType == null ? 0 : dataType.hashCode());
        result = 31 * result + (nullable ? 1 : 0);
        return result;
    }

    @Override
    public String toString() {
        return "JQuickFieldMeta{name=" + name + ", label=" + label + ", dataType=" + dataType + ", nullable=" + nullable + '}';
    }
}
