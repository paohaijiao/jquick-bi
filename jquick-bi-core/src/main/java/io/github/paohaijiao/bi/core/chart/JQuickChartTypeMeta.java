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
package io.github.paohaijiao.bi.core.chart;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Objects;

/**
 * 图表类型元信息，描述一个通过 SPI 注册的图表类型。
 *
 * */
public final class JQuickChartTypeMeta {

    private final String name;

    private final int order;

    private final String type;

    private final String description;

    private final Class<?> source;

    private JQuickChartTypeMeta(String name, int order, String type, String description, Class<?> source) {
        this.name = name;
        this.order = order;
        this.type = type;
        this.description = description;
        this.source = source;
    }

    /**
     * 从注解构建元信息。
     *
     * @param spi    SPI 注解，不可为 null
     * @param source 声明该注解的类
     * @return 元信息
     */
    public static JQuickChartTypeMeta of(JQuickSpi spi, Class<?> source) {
        if (spi == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "SPI 注解不能为 null");
        }
        String type = spi.type() == null ? "" : spi.type().trim();
        if (type.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "SPI 类型标识不能为空");
        }
        String name = spi.name() == null || spi.name().trim().isEmpty() ? type : spi.name().trim();
        return new JQuickChartTypeMeta(name, spi.order(), type, spi.description() == null ? "" : spi.description(), source);
    }

    /**
     * 从内置枚举构建元信息，order 固定为 -1，保证内置类型排在 SPI 扩展之前。
     *
     * @param type 内置枚举类型，不可为 null
     * @return 元信息
     */
    public static JQuickChartTypeMeta ofBuiltin(JQuickChartType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "内置图表类型不能为 null");
        }
        return new JQuickChartTypeMeta(type.name(), -1, type.name(), "内置图表类型", null);
    }

    public String getName() {
        return name;
    }

    public int getOrder() {
        return order;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public Class<?> getSource() {
        return source;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JQuickChartTypeMeta)) {
            return false;
        }
        JQuickChartTypeMeta that = (JQuickChartTypeMeta) other;
        return order == that.order && type.equals(that.type) && name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, order, type);
    }

    @Override
    public String toString() {
        return "JQuickChartTypeMeta{name='" + name + "', order=" + order + ", type='" + type + "'}";
    }
}
