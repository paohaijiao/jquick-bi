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
package io.github.paohaijiao.bi.integration;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementDefinition;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;

import java.util.Map;
import java.util.Set;

/**
 * 测试用自定义 HTML 元素定义。
 */
@Priority(1)
public final class JQuickIntegrationTestElementDefinition implements JQuickElementDefinition {

    private final JQuickBIAstElementDefinition delegate = JQuickBIAstElementDefinition
            .builder("integration-card")
            .children(true)
            .commonAttributes()
            .styles("width", "color")
            .defaultAttribute("data-source", "integration")
            .build();

    @Override
    public String getTag() {
        return delegate.getTag();
    }

    @Override
    public boolean isSelfClosing() {
        return delegate.isSelfClosing();
    }

    @Override
    public boolean allowsChildren() {
        return delegate.allowsChildren();
    }

    @Override
    public Set<String> getAllowedAttributes() {
        return delegate.getAllowedAttributes();
    }

    @Override
    public Set<String> getAllowedStyles() {
        return delegate.getAllowedStyles();
    }

    @Override
    public JQuickAttributeDefinition getAttributeDefinition(String name) {
        return delegate.getAttributeDefinition(name);
    }

    @Override
    public Map<String, Object> defaultAttributes() {
        return delegate.defaultAttributes();
    }

    @Override
    public JQuickFeatureTier getFeatureTier() {
        return delegate.getFeatureTier();
    }

    @Override
    public JQuickFeatureKey getFeatureKey() {
        return delegate.getFeatureKey();
    }
}
