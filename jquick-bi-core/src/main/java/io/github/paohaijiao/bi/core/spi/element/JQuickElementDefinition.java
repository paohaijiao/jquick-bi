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
package io.github.paohaijiao.bi.core.spi.element;

import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * HTML 元素定义 SPI。元素、属性、默认值与功能层级由定义方声明，授权判定由 JQuickLicense 完成。
 *
 * <p>线程安全：实现需无状态或线程安全，返回的集合应为不可变视图。</p>
 */
public interface JQuickElementDefinition {

    /**
     * 返回元素标签名。
     *
     * @return 标签名
     */
    String getTag();

    /**
     * 返回是否为自闭合标签。
     *
     * @return 自闭合返回 true
     */
    boolean isSelfClosing();

    /**
     * 返回是否允许子节点。
     *
     * @return 允许返回 true
     */
    boolean allowsChildren();

    /**
     * 返回允许的属性白名单。
     *
     * @return 属性名集合
     */
    Set<String> getAllowedAttributes();

    /**
     * 返回允许的样式属性白名单。
     *
     * @return 样式属性名集合
     */
    Set<String> getAllowedStyles();

    /**
     * 返回指定属性的定义。
     *
     * @param name 属性名
     * @return 属性定义，未声明返回 null
     */
    JQuickAttributeDefinition getAttributeDefinition(String name);

    /**
     * 返回属性默认值映射。
     *
     * @return 默认值映射，无默认值时返回空映射
     */
    default Map<String, Object> defaultAttributes() {
        return Collections.emptyMap();
    }

    /**
     * 返回单个属性的默认值。
     *
     * @param name 属性名
     * @return 默认值，未声明返回 null
     */
    default Object defaultValue(String name) {
        return defaultAttributes().get(name);
    }

    /**
     * 返回元素功能层级。
     *
     * @return 功能层级，不可为 null
     */
    JQuickFeatureTier getFeatureTier();

    /**
     * 返回元素授权标识。
     *
     * @return 授权标识，免费元素返回 null
     */
    JQuickFeatureKey getFeatureKey();
}
