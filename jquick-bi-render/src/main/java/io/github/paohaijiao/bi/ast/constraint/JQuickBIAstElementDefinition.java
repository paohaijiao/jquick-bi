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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;
import lombok.Data;

import java.util.*;

/**
 * AST 元素定义。属性、样式、子节点、默认值与授权信息集中在这里。
 */
@Data
public class JQuickBIAstElementDefinition implements JQuickElementDefinition {

    private final String tag;

    private final boolean selfClosing;

    private final boolean allowsChildren;

    private final boolean supported;

    private final Set<String> allowedAttributes;

    private final Set<String> allowedStyles;

    private final Set<String> allowedChildren;

    private final Map<String, JQuickAttributeDefinition> attributes;

    private final Map<String, JQuickBIAstValueRule> attributeRules;

    private final Map<String, Object> defaultAttributes;

    private final Map<String, Object> defaultStyles;

    private final String fallbackTag;

    private final JQuickFeatureTier featureTier;

    private final JQuickFeatureKey featureKey;

    /**
     * 构造元素定义。
     *
     * @param builder 构建器
     */
    protected JQuickBIAstElementDefinition(Builder builder) {
        this.tag = builder.tag;
        this.selfClosing = builder.selfClosing;
        this.allowsChildren = builder.allowsChildren;
        this.supported = builder.supported;
        this.allowedAttributes = Collections.unmodifiableSet(new LinkedHashSet<String>(builder.allowedAttributes));
        this.allowedStyles = Collections.unmodifiableSet(new LinkedHashSet<String>(builder.allowedStyles));
        this.allowedChildren = Collections.unmodifiableSet(new LinkedHashSet<String>(builder.allowedChildren));
        this.attributes = Collections.unmodifiableMap(new LinkedHashMap<String, JQuickAttributeDefinition>(builder.attributes));
        this.attributeRules = Collections.unmodifiableMap(new LinkedHashMap<String, JQuickBIAstValueRule>(builder.attributeRules));
        this.defaultAttributes = Collections.unmodifiableMap(new LinkedHashMap<String, Object>(builder.defaultAttributes));
        this.defaultStyles = Collections.unmodifiableMap(new LinkedHashMap<String, Object>(builder.defaultStyles));
        this.fallbackTag = builder.fallbackTag;
        this.featureTier = builder.featureTier;
        this.featureKey = builder.featureKey == null && featureTier != JQuickFeatureTier.FREE ? JQuickFeatureKey.of("element." + tag, featureTier) : builder.featureKey;
    }

    /**
     * 创建构建器。
     *
     * @param tag 标签名
     * @return 构建器
     */
    public static Builder builder(String tag) {
        return new Builder(tag);
    }

    @Override
    public String getTag() {
        return tag;
    }

    @Override
    public boolean isSelfClosing() {
        return selfClosing;
    }

    @Override
    public boolean allowsChildren() {
        return allowsChildren;
    }

    @Override
    public Set<String> getAllowedAttributes() {
        return allowedAttributes;
    }

    @Override
    public Set<String> getAllowedStyles() {
        return allowedStyles;
    }

    @Override
    public JQuickAttributeDefinition getAttributeDefinition(String name) {
        return attributes.get(name);
    }

    /**
     * 返回属性取值规则
     */
    public JQuickBIAstValueRule getAttributeRule(String name) {
        return attributeRules.get(name);
    }

    @Override
    public Map<String, Object> defaultAttributes() {
        return defaultAttributes;
    }

    /**
     * 返回元素级样式默认值
     */
    public Map<String, Object> defaultStyles() {
        return defaultStyles;
    }

    /**
     * 返回允许的子元素集合，空集合表示不限制
     */
    public Set<String> allowedChildren() {
        return allowedChildren;
    }

    @Override
    public JQuickFeatureTier getFeatureTier() {
        return featureTier;
    }

    @Override
    public JQuickFeatureKey getFeatureKey() {
        return featureKey;
    }

    /**
     * 元素定义构建器。
     */
    public static final class Builder {

        private final String tag;

        private final Set<String> allowedAttributes = new LinkedHashSet<String>();

        private final Set<String> allowedStyles = new LinkedHashSet<String>();

        private final Set<String> allowedChildren = new LinkedHashSet<String>();

        private final Map<String, JQuickAttributeDefinition> attributes = new LinkedHashMap<String, JQuickAttributeDefinition>();

        private final Map<String, JQuickBIAstValueRule> attributeRules = new LinkedHashMap<String, JQuickBIAstValueRule>();

        private final Map<String, Object> defaultAttributes = new LinkedHashMap<String, Object>();

        private final Map<String, Object> defaultStyles = new LinkedHashMap<String, Object>();

        private boolean selfClosing;

        private boolean allowsChildren;

        private boolean supported = true;

        private String fallbackTag;

        private JQuickFeatureTier featureTier = JQuickFeatureTier.FREE;

        private JQuickFeatureKey featureKey;

        private Builder(String tag) {
            if (tag == null || tag.trim().isEmpty()) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素标签名不能为空");
            }
            this.tag = tag;
        }

        /**
         * 设置自闭合标记
         */
        public Builder selfClosing(boolean selfClosing) {
            this.selfClosing = selfClosing;
            return this;
        }

        /**
         * 设置是否允许子节点
         */
        public Builder children(boolean allowsChildren) {
            this.allowsChildren = allowsChildren;
            return this;
        }

        /**
         * 设置是否可用
         */
        public Builder supported(boolean supported) {
            this.supported = supported;
            return this;
        }

        /**
         * 设置允许的子元素
         */
        public Builder childTags(String... tags) {
            Collections.addAll(allowedChildren, tags);
            return this;
        }

        /**
         * 设置降级标签
         */
        public Builder fallback(String fallbackTag) {
            this.fallbackTag = fallbackTag;
            return this;
        }

        /**
         * 设置功能层级与授权标识
         */
        public Builder tier(JQuickFeatureTier tier) {
            this.featureTier = tier == null ? JQuickFeatureTier.FREE : tier;
            return this;
        }

        /**
         * 设置授权标识
         */
        public Builder featureKey(JQuickFeatureKey featureKey) {
            this.featureKey = featureKey;
            return this;
        }

        /**
         * 添加普通属性定义
         */
        public Builder attribute(String name, String type, JQuickBIAstValueRule rule) {
            JQuickAttributeDefinition definition = new JQuickAttributeDefinition(name, type);
            definition.setEscapeStrategy(io.github.paohaijiao.bi.core.render.JQuickEscapeStrategy.HTML_ATTRIBUTE);
            attributes.put(name, definition);
            attributeRules.put(name, rule);
            allowedAttributes.add(name);
            return this;
        }

        /**
         * 添加布尔属性定义
         */
        public Builder booleanAttribute(String name) {
            JQuickAttributeDefinition definition = new JQuickAttributeDefinition(name, "boolean");
            definition.setBooleanAttribute(true);
            definition.setDefaultValue(Boolean.FALSE);
            attributes.put(name, definition);
            attributeRules.put(name, JQuickBIAstValueRules.BOOLEAN);
            allowedAttributes.add(name);
            return this;
        }

        /**
         * 添加通用 id/class/data-* 属性
         */
        public Builder commonAttributes() {
            attribute("id", "string", JQuickBIAstValueRules.NON_EMPTY_TEXT);
            attribute("class", "string", JQuickBIAstValueRules.TEXT);
            return this;
        }

        /**
         * 设置允许的全部样式属性
         */
        public Builder styles(String... styles) {
            for (String style : styles) {
                allowedStyles.add(JQuickBIAstStyleRegistry.normalize(style));
            }
            return this;
        }

        /**
         * 设置允许全部清单样式
         */
        public Builder allStyles() {
            allowedStyles.addAll(JQuickBIAstStyleRegistry.names());
            return this;
        }

        /**
         * 添加属性默认值
         */
        public Builder defaultAttribute(String name, Object value) {
            defaultAttributes.put(name, value);
            return this;
        }

        /**
         * 添加样式默认值
         */
        public Builder defaultStyle(String name, Object value) {
            String normalized = JQuickBIAstStyleRegistry.normalize(name);
            defaultStyles.put(normalized, value);
            allowedStyles.add(normalized);
            return this;
        }

        /**
         * 构建元素定义
         */
        public JQuickBIAstElementDefinition build() {
            return new JQuickBIAstElementDefinition(this);
        }
    }
}
