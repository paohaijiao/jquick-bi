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
package io.github.paohaijiao.bi.core.license;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 元素或属性的授权标识，例如 element.chart.gauge、attr.style.grid。
 *
 * <p>线程安全：实例不可变，可安全共享。</p>
 */
public final class JQuickFeatureKey {

    private final String key;

    private final JQuickFeatureTier tier;

    /**
     * 构造授权标识。
     *
     * @param key  标识字符串，不可为空
     * @param tier 功能层级，不可为 null
     * @throws JQuickBIException 参数为空
     */
    public JQuickFeatureKey(String key, JQuickFeatureTier tier) {
        if (key == null || key.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "授权标识不能为空");
        }
        if (tier == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "功能层级不能为 null");
        }
        this.key = key;
        this.tier = tier;
    }

    /**
     * 构造授权标识。
     *
     * @param key  标识字符串
     * @param tier 功能层级
     * @return 授权标识
     */
    public static JQuickFeatureKey of(String key, JQuickFeatureTier tier) {
        return new JQuickFeatureKey(key, tier);
    }

    /**
     * 返回标识字符串。
     *
     * @return 标识字符串
     */
    public String getKey() {
        return key;
    }

    /**
     * 返回功能层级。
     *
     * @return 功能层级
     */
    public JQuickFeatureTier getTier() {
        return tier;
    }

    /**
     * 判断是否属于免费层级。
     *
     * @return 免费返回 true
     */
    public boolean isFree() {
        return tier == JQuickFeatureTier.FREE;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JQuickFeatureKey)) {
            return false;
        }
        JQuickFeatureKey that = (JQuickFeatureKey) other;
        return key.equals(that.key) && tier == that.tier;
    }

    @Override
    public int hashCode() {
        return 31 * key.hashCode() + tier.hashCode();
    }

    @Override
    public String toString() {
        return key + "(" + tier + ")";
    }
}
