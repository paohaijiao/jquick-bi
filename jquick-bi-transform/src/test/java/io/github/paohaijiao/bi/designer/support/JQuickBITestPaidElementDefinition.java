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
package io.github.paohaijiao.bi.designer.support;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 测试用付费元素定义。
 */
@Priority(100)
public final class JQuickBITestPaidElementDefinition implements JQuickElementDefinition {

    @Override
    public String getTag() {
        return "paid";
    }

    @Override
    public boolean isSelfClosing() {
        return false;
    }

    @Override
    public boolean allowsChildren() {
        return false;
    }

    @Override
    public Set<String> getAllowedAttributes() {
        return Collections.<String>emptySet();
    }

    @Override
    public Set<String> getAllowedStyles() {
        return Collections.<String>emptySet();
    }

    @Override
    public JQuickAttributeDefinition getAttributeDefinition(String name) {
        return null;
    }

    @Override
    public Map<String, Object> defaultAttributes() {
        Map<String, Object> defaults = new LinkedHashMap<String, Object>();
        defaults.put("tag", "paid");
        return defaults;
    }

    @Override
    public JQuickFeatureTier getFeatureTier() {
        return JQuickFeatureTier.PAID;
    }

    @Override
    public JQuickFeatureKey getFeatureKey() {
        return JQuickFeatureKey.of("element.paid", JQuickFeatureTier.PAID);
    }
}
