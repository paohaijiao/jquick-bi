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
package io.github.paohaijiao.bi.query.adapter;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorTypeRule;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 把数据源大类与子类型映射为连接器类型代码的门面。
 *
 */
public final class JQuickBIConnectorTypeResolver {

    private static final CopyOnWriteArrayList<JQuickBIConnectorTypeRule> RUNTIME_RULES = new CopyOnWriteArrayList<JQuickBIConnectorTypeRule>();

    private JQuickBIConnectorTypeResolver() {
    }

    /**
     * 运行时注册自定义类型规则，优先于 SPI 规则；后注册者先被选中。
     */
    public static void registerRule(JQuickBIConnectorTypeRule rule) {
        if (rule == null || rule.getType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "连接器类型规则及其大类不能为 null");
        }
        RUNTIME_RULES.add(0, rule);
    }

    /**
     * 移除运行时注册的自定义类型规则。
     */
    public static void unregisterRule(JQuickBIConnectorTypeRule rule) {
        if (rule != null) {
            RUNTIME_RULES.remove(rule);
        }
    }

    /**
     * 清空全部运行时注册的自定义类型规则，仅保留 SPI 规则。
     */
    public static void clearRuntimeRules() {
        RUNTIME_RULES.clear();
    }

    /**
     * 由数据源配置推导连接器类型代码。
     */
    public static String resolve(JQuickDataSourceConfig config) {
        if (config == null || config.getType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "数据源配置缺少类型");
        }
        JQuickBIConnectorTypeRule rule = ruleFor(config.getType());
        if (rule == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "不支持的数据源类型: " + config.getType());
        }
        return rule.resolve(config);
    }

    /**
     * 判定给定大类是否支持指定子类型。
     */
    public static boolean isSupportedSubType(JQuickDataSourceType type, String subType) {
        if (type == null || subType == null) {
            return false;
        }
        JQuickBIConnectorTypeRule rule = ruleFor(type);
        return rule != null && rule.supportsSubType(subType);
    }

    private static JQuickBIConnectorTypeRule ruleFor(JQuickDataSourceType type) {
        for (JQuickBIConnectorTypeRule rule : RUNTIME_RULES) {
            if (rule.getType() == type) {
                return rule;
            }
        }
        for (JQuickBIConnectorTypeRule rule : JQuickSpiRegistry.byPriority(JQuickBIConnectorTypeRule.class)) {
            if (rule.getType() == type) {
                return rule;
            }
        }
        return null;
    }
}
