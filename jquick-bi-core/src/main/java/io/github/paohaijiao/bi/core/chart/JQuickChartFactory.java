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

import io.github.paohaijiao.bi.core.chart.spi.JQuickChartSpiLoader;
import io.github.paohaijiao.bi.core.chart.spi.JQuickChartTypeMeta;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.ArrayList;
import java.util.UUID;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 图表工厂。统一按字符串类型标识解析内置枚举类型与 SPI 扩展类型并创建图表实例。
 *
 */
public final class JQuickChartFactory {

    private JQuickChartFactory() {
    }

    /**
     * 按类型标识创建图表。
     *
     * @param type 类型标识，可为枚举名或 SPI 注册的 type
     * @return 图表实例
     */
    public static JQuickChart create(String type) {
        JQuickChartTypeMeta meta = resolve(type);
        if (meta == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "未注册的图表类型: " + type);
        }
        JQuickChart chart = new JQuickChart();
        chart.setId(UUID.randomUUID().toString());
        JQuickChartType builtin = builtin(type);
        if (builtin != null) {
            chart.setType(builtin);
        } else {
            chart.setTypeKey(meta.getType());
        }
        return chart;
    }

    /**
     * 按内置枚举创建图表。
     *
     * @param type 内置枚举类型，不可为 null
     * @return 图表实例
     */
    public static JQuickChart create(JQuickChartType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "图表类型不能为 null");
        }
        JQuickChart chart = new JQuickChart();
        chart.setId(UUID.randomUUID().toString());
        chart.setType(type);
        return chart;
    }

    /**
     * 解析类型对应的元信息。内置枚举与 SPI 扩展均可解析。
     *
     * @param type 类型标识
     * @return 元信息，未找到返回 null
     */
    public static JQuickChartTypeMeta resolve(String type) {
        if (type == null || type.trim().isEmpty()) {
            return null;
        }
        JQuickChartType builtin = builtin(type);
        if (builtin != null) {
            return JQuickChartTypeMeta.ofBuiltin(builtin);
        }
        return JQuickChartSpiLoader.resolve(type);
    }

    /**
     * 类型是否已注册（内置或 SPI）。
     *
     * @param type 类型标识
     * @return 已注册返回 true
     */
    public static boolean supports(String type) {
        return resolve(type) != null;
    }

    /**
     * 返回全部可用类型元信息：内置枚举在前，SPI 扩展在后（按 order 排序）。
     *
     * @return 元信息列表，不可修改
     */
    public static List<JQuickChartTypeMeta> types() {
        List<JQuickChartTypeMeta> result = new ArrayList<JQuickChartTypeMeta>();
        for (JQuickChartType builtin : JQuickChartType.values()) {
            result.add(JQuickChartTypeMeta.ofBuiltin(builtin));
        }
        result.addAll(JQuickChartSpiLoader.all());
        return Collections.unmodifiableList(result);
    }

    private static JQuickChartType builtin(String type) {
        String key = type.trim();
        try {
            return JQuickChartType.valueOf(key.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
