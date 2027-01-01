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
package io.github.paohaijiao.bi.ast.node;

import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementDefinition;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementRegistry;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstStyleProperty;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstStyleRegistry;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstAttributeIsolation;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstElementIsolation;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstLicenseGuard;
import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializerConfig;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * HTML 元素节点。属性、样式、子节点与授权判定均按元素定义执行。
 */
@Data
public class JQuickBIAstElement extends JQuickBIAstNode {

    private final JQuickBIAstElementDefinition definition;

    private final Map<String, Object> attributes = new LinkedHashMap<String, Object>();

    private final Map<String, Object> styles = new LinkedHashMap<String, Object>();

    private final JQuickBIContext context;

    private final JQuickBIAstSerializerConfig config;

    private final boolean strict;

    private String tag;

    private boolean creationBlocked;

    private boolean skipped;

    private boolean creationPlaceholder;

    private String fallbackTag;

    private JQuickFeatureKey blockedFeatureKey;

    private JQuickBIAstElement(String tag, JQuickBIContext context, JQuickBIAstSerializerConfig config, boolean strict) {
        JQuickBIAstElementDefinition found = JQuickBIAstElementRegistry.lookup(tag);
        if (found == null) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "不支持的元素: " + tag);
        }
        if (!found.isSupported()) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素当前不可用: " + tag);
        }
        this.tag = found.getTag();
        this.definition = found;
        this.context = context;
        this.config = config == null ? JQuickBIAstSerializerConfig.defaultConfig() : config;
        this.strict = strict;
        applyDefaults();
        if (!JQuickBIAstLicenseGuard.beforeCreate(found, context)) {
            applyCreationBlock();
        }
    }

    /**
     * 创建元素节点，使用严格校验
     */
    public static JQuickBIAstElement create(String tag) {
        return create(tag, null, null, true);
    }

    /**
     * 创建元素节点并绑定上下文
     */
    public static JQuickBIAstElement create(String tag, JQuickBIContext context) {
        return create(tag, context, null, true);
    }

    /**
     * 创建元素节点，可指定序列化配置
     */
    public static JQuickBIAstElement create(String tag, JQuickBIContext context, JQuickBIAstSerializerConfig config) {
        return create(tag, context, config, true);
    }

    /**
     * 创建元素节点，由调用方指定是否严格拒绝非法属性
     */
    public static JQuickBIAstElement create(String tag, JQuickBIContext context, JQuickBIAstSerializerConfig config, boolean strict) {
        return new JQuickBIAstElement(tag, context, config, strict);
    }

    @Override
    public String getNodeName() {
        return tag;
    }

    @Override
    protected JQuickBIContext context() {
        return context;
    }

    /**
     * 返回属性不可修改视图
     */
    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * 返回样式不可修改视图
     */
    public Map<String, Object> getStyles() {
        return Collections.unmodifiableMap(styles);
    }

    /**
     * 返回属性值
     */
    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    /**
     * 返回样式值
     */
    public Object getStyle(String name) {
        return styles.get(JQuickBIAstStyleRegistry.normalize(name));
    }

    /**
     * 设置属性。非严格模式会丢弃不在白名单内的属性
     */
    public JQuickBIAstElement setAttribute(String name, Object value) {
        setAttribute(name, value, strict);
        return this;
    }

    /**
     * 设置样式属性。非严格模式会丢弃不在白名单内的样式
     */
    public JQuickBIAstElement setStyle(String name, Object value) {
        setStyle(name, value, strict);
        return this;
    }

    @Override
    protected void beforeAppend(JQuickBIAstNode child) {
        if (creationBlocked && skipped) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "已隔离元素不能追加子节点");
        }
        if (!definition.allowsChildren()) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素 " + tag + " 不允许子节点");
        }
        if (child instanceof JQuickBIAstElement) {
            JQuickBIAstElementRegistry.validateChild(tag, ((JQuickBIAstElement) child).getTag());
        } else if (child instanceof JQuickBIAstText) {
            JQuickBIAstElementRegistry.validateText(tag, ((JQuickBIAstText) child).getText());
        } else if (child instanceof JQuickBIAstRaw || child instanceof JQuickBIAstComment) {
            if ("svg".equals(tag) || "tree".equals(tag) || "htmlPageBreak".equals(tag)) {
                throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素 " + tag + " 不接受原始内容或注释");
            }
        }
    }

    @Override
    public JQuickBIAstNode clone() {
        JQuickBIAstElement copy = new JQuickBIAstElement(tag, context, config, strict);
        copy.attributes.putAll(attributes);
        copy.styles.putAll(styles);
        copy.creationBlocked = creationBlocked;
        copy.skipped = skipped;
        copy.creationPlaceholder = creationPlaceholder;
        copy.fallbackTag = fallbackTag;
        copy.blockedFeatureKey = blockedFeatureKey;
        cloneChildrenTo(copy);
        return copy;
    }

    private void applyDefaults() {
        for (Map.Entry<String, Object> entry : definition.defaultAttributes().entrySet()) {
            attributes.put(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, Object> entry : definition.defaultStyles().entrySet()) {
            styles.put(entry.getKey(), entry.getValue());
        }
    }

    private void applyCreationBlock() {
        creationBlocked = true;
        blockedFeatureKey = definition.getFeatureKey();
        JQuickBIAstElementIsolation strategy = config.getElementIsolation();
        if (strategy == JQuickBIAstElementIsolation.THROW) {
            JQuickBIAstLicenseGuard.onBlocked(blockedFeatureKey, context, "element-throw");
            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "元素未授权: " + tag);
        }
        if (strategy == JQuickBIAstElementIsolation.FALLBACK && definition.getFallbackTag() != null) {
            fallbackTag = definition.getFallbackTag();
            tag = fallbackTag;
            creationPlaceholder = false;
            JQuickBIAstLicenseGuard.onBlocked(blockedFeatureKey, context, "element-fallback");
            return;
        }
        if (strategy == JQuickBIAstElementIsolation.PLACEHOLDER) {
            tag = "p";
            fallbackTag = "p";
            skipped = false;
            creationPlaceholder = true;
            JQuickBIAstLicenseGuard.onBlocked(blockedFeatureKey, context, "element-placeholder");
            return;
        }
        skipped = true;
        JQuickBIAstLicenseGuard.onBlocked(blockedFeatureKey, context, "element-skip");
    }

    private void setAttribute(String name, Object value, boolean strictMode) {
        if (creationBlocked) {
            return;
        }
        String normalized;
        try {
            normalized = JQuickBIAstElementRegistry.validateAttribute(tag, name, value);
        } catch (JQuickBIException failure) {
            if (strictMode) {
                throw failure;
            }
            return;
        }
        if ("style".equals(normalized)) {
            applyStyleValue(value, strictMode);
            return;
        }
        JQuickAttributeDefinition attributeDefinition = definition.getAttributeDefinition(normalized);
        if (attributeDefinition == null) {
            attributeDefinition = new JQuickAttributeDefinition(normalized, "string");
        }
        if (!JQuickBIAstLicenseGuard.beforeSetAttribute(attributeDefinition, context)) {
            handleAttributeBlock(attributeDefinition.getFeatureKey(), normalized, value, strictMode);
            return;
        }
        attributes.put(normalized, value == null ? "" : value);
    }

    private void setStyle(String name, Object value, boolean strictMode) {
        if (creationBlocked) {
            return;
        }
        String normalized;
        try {
            normalized = JQuickBIAstElementRegistry.validateStyle(tag, name, value);
        } catch (JQuickBIException failure) {
            if (strictMode) {
                throw failure;
            }
            return;
        }
        JQuickBIAstStyleProperty property = JQuickBIAstStyleRegistry.get(normalized);
        if (!JQuickBIAstLicenseGuard.attributeAllowed(property.getFeatureKey(), context)) {
            handleAttributeBlock(property.getFeatureKey(), normalized, value, strictMode);
            return;
        }
        styles.put(normalized, value);
    }

    private void applyStyleValue(Object value, boolean strictMode) {
        if (value instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                setStyle(String.valueOf(entry.getKey()), entry.getValue(), strictMode);
            }
            return;
        }
        if (value == null) {
            return;
        }
        String raw = String.valueOf(value);
        for (String declaration : raw.split(";")) {
            int colon = declaration.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            setStyle(declaration.substring(0, colon).trim(), declaration.substring(colon + 1).trim(), strictMode);
        }
    }

    private void handleAttributeBlock(JQuickFeatureKey featureKey, String name, Object value, boolean strictMode) {
        JQuickBIAstAttributeIsolation strategy = config.getAttributeIsolation();
        JQuickBIAstLicenseGuard.onBlocked(featureKey, context, "attribute-" + strategy.name().toLowerCase());
        if (strategy == JQuickBIAstAttributeIsolation.THROW && strictMode) {
            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "属性未授权: " + name);
        }
        if (strategy == JQuickBIAstAttributeIsolation.DEFAULT) {
            Object fallback = definition.defaultValue(name);
            JQuickBIAstStyleProperty property = JQuickBIAstStyleRegistry.get(name);
            if (fallback == null && property != null) {
                fallback = property.getDefaultValue();
            }
            if (fallback != null && property != null && property.getFeatureKey() == null) {
                styles.put(name, fallback);
            } else if (fallback != null && definition.defaultValue(name) != null) {
                attributes.put(name, fallback);
            }
            return;
        }
        if (strategy == JQuickBIAstAttributeIsolation.PLACEHOLDER) {
            attributes.put("data-unavailable", "true");
        }
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }
}
