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
package io.github.paohaijiao.bi.designer.material;

import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 物料面板条目。条目只描述可拖拽来源，不持有画布元素实例。
 */
@Data
public final class JQuickBIMaterial {

    private final String id;

    private final String label;

    private final String kind;

    private final String elementTag;

    private final String chartType;

    private final JQuickFeatureTier featureTier;

    private final JQuickFeatureKey featureKey;

    private final Map<String, Object> defaults;

    /**
     * 构造物料条目
     */
    public JQuickBIMaterial(String id, String label, String kind, String elementTag, String chartType, JQuickFeatureTier tier, JQuickFeatureKey featureKey, Map<String, Object> defaults) {
        if (id == null || id.trim().isEmpty() || kind == null || kind.trim().isEmpty()) {
            throw new IllegalArgumentException("物料标识与类型不能为空");
        }
        this.id = id;
        this.label = label == null ? id : label;
        this.kind = kind;
        this.elementTag = elementTag;
        this.chartType = chartType;
        this.featureTier = tier == null ? JQuickFeatureTier.FREE : tier;
        this.featureKey = featureKey;
        this.defaults = defaults == null ? Collections.<String, Object>emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, Object>(defaults));
    }

    /**
     * 返回可序列化的物料描述
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("id", id);
        result.put("label", label);
        result.put("kind", kind);
        result.put("elementTag", elementTag);
        result.put("chartType", chartType);
        result.put("featureTier", featureTier.name());
        result.put("featureKey", featureKey == null ? null : featureKey.getKey());
        result.put("defaults", new LinkedHashMap<String, Object>(defaults));
        return result;
    }
}
