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
package io.github.paohaijiao.bi.ast.constraint;

import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import lombok.Data;

/**
 * 样式属性定义。来源为样式属性清单中的 76 个键。
 */
@Data
public final class JQuickBIAstStyleProperty {

    private final String name;

    private final String cssName;

    private final String category;

    private final Object defaultValue;

    private final JQuickBIAstValueRule rule;

    private final JQuickFeatureKey featureKey;

    /**
     * 构造样式属性定义
     */
    public JQuickBIAstStyleProperty(String name, String cssName, String category, Object defaultValue, JQuickBIAstValueRule rule, JQuickFeatureTier tier) {
        this.name = name;
        this.cssName = cssName;
        this.category = category;
        this.defaultValue = defaultValue;
        this.rule = rule;
        this.featureKey = tier == null || tier == JQuickFeatureTier.FREE ? null : JQuickFeatureKey.of("style." + name, tier);
    }

}
