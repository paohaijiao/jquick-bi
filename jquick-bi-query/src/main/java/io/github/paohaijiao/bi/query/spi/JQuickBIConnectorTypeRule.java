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
package io.github.paohaijiao.bi.query.spi;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;

import java.util.Locale;
import java.util.Set;

/**
 * 连接器类型判定规则 SPI。
 */
public interface JQuickBIConnectorTypeRule {

    /**
     * 该规则负责的数据源大类。
     */
    JQuickDataSourceType getType();

    /**
     * 固定连接器类型代码；非 null 时直接返回并忽略子类型（例如 REST 映射为 CURL）。
     */
    default String fixedConnectorType() {
        return null;
    }

    /**
     * 支持的子类型集合（统一大写）；返回 null 表示不限制子类型。
     */
    default Set<String> supportedSubTypes() {
        return null;
    }

    /**
     * 判定子类型是否受该规则支持。
     */
    default boolean supportsSubType(String subType) {
        if (subType == null || subType.trim().isEmpty()) {
            return false;
        }
        Set<String> allowed = supportedSubTypes();
        if (allowed == null) {
            return true;
        }
        return allowed.contains(subType.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * 由数据源配置推导连接器类型代码。
     */
    default String resolve(JQuickDataSourceConfig config) {
        if (config == null || config.getType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "数据源配置缺少类型");
        }
        String fixed = fixedConnectorType();
        if (fixed != null) {
            return fixed;
        }
        String subType = config.getSubType();
        if (subType == null || !subType.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "连接器子类型不合法: " + subType);
        }
        return subType.toUpperCase(Locale.ROOT);
    }
}
