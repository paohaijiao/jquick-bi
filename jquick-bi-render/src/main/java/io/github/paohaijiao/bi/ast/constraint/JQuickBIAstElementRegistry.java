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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 元素注册表。按标签名查找定义，按优先级仲裁覆盖，并集中执行元素与属性约束。
 */
public final class JQuickBIAstElementRegistry {

    private static final Pattern BINDING_PATTERN = Pattern.compile("^(\\$\\{[^}]+\\}|&\\{[^}]+\\}|&[A-Za-z_][A-Za-z0-9_]*)$");

    private static final Map<String, JQuickBIAstElementDefinition> DEFINITIONS = new ConcurrentHashMap<String, JQuickBIAstElementDefinition>();

    private static final Map<String, Integer> PRIORITIES = new ConcurrentHashMap<String, Integer>();

    static {
        List<JQuickElementDefinition> loaded = JQuickSpiRegistry.byPriority(JQuickElementDefinition.class);
        for (JQuickElementDefinition definition : loaded) {
            register(toDefinition(definition), priorityOf(definition));
        }
        if (DEFINITIONS.isEmpty()) {
            registerBuiltins();
        }
    }

    private JQuickBIAstElementRegistry() {
    }

    /**
     * 注册或覆盖元素定义
     */
    public static void register(JQuickBIAstElementDefinition definition, int priority) {
        if (definition == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素定义不能为 null");
        }
        String tag = definition.getTag();
        Integer existing = PRIORITIES.get(tag);
        if (existing != null && existing.intValue() <= priority) {
            return;
        }
        DEFINITIONS.put(tag, definition);
        PRIORITIES.put(tag, priority);
    }

    /**
     * 按标签名查找定义
     */
    public static JQuickBIAstElementDefinition lookup(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return null;
        }
        String raw = tag.trim();
        JQuickBIAstElementDefinition exact = DEFINITIONS.get(raw);
        if (exact != null) {
            return exact;
        }
        for (Map.Entry<String, JQuickBIAstElementDefinition> entry : DEFINITIONS.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(raw)) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * 返回当前可用的标签名清单
     */
    public static List<String> supported() {
        List<String> result = new ArrayList<String>();
        for (Map.Entry<String, JQuickBIAstElementDefinition> entry : DEFINITIONS.entrySet()) {
            if (entry.getValue().isSupported()) {
                result.add(entry.getKey());
            }
        }
        Collections.sort(result);
        return Collections.unmodifiableList(result);
    }

    /**
     * 返回已注册的标签名清单，包含不可用元素
     */
    public static List<String> allTags() {
        List<String> result = new ArrayList<String>(DEFINITIONS.keySet());
        Collections.sort(result);
        return Collections.unmodifiableList(result);
    }

    /**
     * 校验属性名与取值
     */
    public static String validateAttribute(String tag, String name, Object value) {
        JQuickBIAstElementDefinition definition = require(tag);
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "属性名不能为空");
        }
        String raw = name.trim();
        boolean dataAttribute = raw.toLowerCase(Locale.ROOT).startsWith("data-");
        if (!dataAttribute && !definition.getAllowedAttributes().contains(raw)) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_ATTRIBUTE_REJECTED, "元素 " + tag + " 不支持属性 " + raw);
        }
        if ("style".equals(raw)) {
            return raw;
        }
        if (dataAttribute) {
            if (value != null && !JQuickBIAstValueRules.TEXT.matches(value)) {
                throw JQuickBIException.of(JQuickErrorCode.HTML_ATTRIBUTE_REJECTED, "data-* 属性取值不合法: " + raw);
            }
            return raw;
        }
        JQuickBIAstValueRule rule = definition.getAttributeRule(raw);
        if (rule != null && value != null && !rule.matches(value)) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_ATTRIBUTE_REJECTED, "属性取值不合法: " + raw + "，允许 " + rule.description());
        }
        return raw;
    }

    /**
     * 校验样式属性名与取值
     */
    public static String validateStyle(String tag, String name, Object value) {
        JQuickBIAstElementDefinition definition = require(tag);
        String normalized = JQuickBIAstStyleRegistry.validate(name, value);
        if (!definition.getAllowedStyles().contains(normalized)) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_ATTRIBUTE_REJECTED, "元素 " + tag + " 不支持样式属性 " + normalized);
        }
        return normalized;
    }

    /**
     * 校验父子关系
     */
    public static void validateChild(String parentTag, String childTag) {
        JQuickBIAstElementDefinition parent = require(parentTag);
        if (!parent.allowsChildren()) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素 " + parentTag + " 不允许子元素");
        }
        Set<String> allowed = parent.allowedChildren();
        if (!allowed.isEmpty() && !allowed.contains(childTag)) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素 " + parentTag + " 不允许子元素 " + childTag);
        }
        if (isTextOnly(parentTag) && !isTextOnly(childTag)) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素 " + parentTag + " 不允许子元素 " + childTag);
        }
    }

    private static boolean isTextOnly(String tag) {
        return "p".equalsIgnoreCase(tag) || "span".equalsIgnoreCase(tag)
                || "h1".equalsIgnoreCase(tag) || "h2".equalsIgnoreCase(tag)
                || "h3".equalsIgnoreCase(tag) || "h4".equalsIgnoreCase(tag)
                || "h5".equalsIgnoreCase(tag) || "h6".equalsIgnoreCase(tag)
                || "button".equalsIgnoreCase(tag) || "checkbox".equalsIgnoreCase(tag)
                || "comboBoxField".equalsIgnoreCase(tag) || "textArea".equalsIgnoreCase(tag)
                || "li".equalsIgnoreCase(tag) || "th".equalsIgnoreCase(tag)
                || "td".equalsIgnoreCase(tag);
    }

    /**
     * 校验元素文本内容
     */
    public static void validateText(String tag, String text) {
        if (text == null) {
            return;
        }
        if ("htmlPageBreak".equals(tag) && !text.trim().isEmpty() && !JQuickBIAstValueRules.PAGE_BREAK.matches(text.trim())) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "htmlPageBreak 内容必须为 next_area / next_page / last_page");
        }
        if (("svg".equals(tag) || "tree".equals(tag)) && !text.trim().isEmpty() && !BINDING_PATTERN.matcher(text.trim()).matches()) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, tag + " 内容必须为 ${key} / &{key} / &name 绑定形式");
        }
    }

    private static JQuickBIAstElementDefinition require(String tag) {
        JQuickBIAstElementDefinition definition = lookup(tag);
        if (definition == null) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "不支持的元素: " + tag);
        }
        if (!definition.isSupported()) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "元素当前不可用: " + tag);
        }
        return definition;
    }

    private static int priorityOf(JQuickElementDefinition definition) {
        Priority annotation = definition.getClass().getAnnotation(Priority.class);
        return annotation == null ? 100 : annotation.value();
    }

    private static JQuickBIAstElementDefinition toDefinition(JQuickElementDefinition source) {
        if (source instanceof JQuickBIAstElementDefinition) {
            return (JQuickBIAstElementDefinition) source;
        }
        JQuickBIAstElementDefinition.Builder builder = JQuickBIAstElementDefinition.builder(source.getTag())
                .children(source.allowsChildren())
                .styles(source.getAllowedStyles().toArray(new String[0]))
                .tier(source.getFeatureTier())
                .featureKey(source.getFeatureKey());
        for (String attribute : source.getAllowedAttributes()) {
            builder.attribute(attribute, "string", JQuickBIAstValueRules.TEXT);
        }
        for (Map.Entry<String, Object> entry : source.defaultAttributes().entrySet()) {
            builder.defaultAttribute(entry.getKey(), entry.getValue());
        }
        return builder.build();
    }

    private static void registerBuiltins() {
        List<JQuickElementDefinition> builtins = new ArrayList<JQuickElementDefinition>();
        builtins.add(new JQuickBIAstBuiltinElements.Pdf());
        builtins.add(new JQuickBIAstBuiltinElements.Body());
        builtins.add(new JQuickBIAstBuiltinElements.H1());
        builtins.add(new JQuickBIAstBuiltinElements.H2());
        builtins.add(new JQuickBIAstBuiltinElements.H3());
        builtins.add(new JQuickBIAstBuiltinElements.H4());
        builtins.add(new JQuickBIAstBuiltinElements.H5());
        builtins.add(new JQuickBIAstBuiltinElements.H6());
        builtins.add(new JQuickBIAstBuiltinElements.P());
        builtins.add(new JQuickBIAstBuiltinElements.Span());
        builtins.add(new JQuickBIAstBuiltinElements.Br());
        builtins.add(new JQuickBIAstBuiltinElements.Tab());
        builtins.add(new JQuickBIAstBuiltinElements.Div());
        builtins.add(new JQuickBIAstBuiltinElements.List());
        builtins.add(new JQuickBIAstBuiltinElements.Li());
        builtins.add(new JQuickBIAstBuiltinElements.Table());
        builtins.add(new JQuickBIAstBuiltinElements.Tr());
        builtins.add(new JQuickBIAstBuiltinElements.Th());
        builtins.add(new JQuickBIAstBuiltinElements.Td());
        builtins.add(new JQuickBIAstBuiltinElements.Image());
        builtins.add(new JQuickBIAstBuiltinElements.Svg());
        builtins.add(new JQuickBIAstBuiltinElements.Tree());
        builtins.add(new JQuickBIAstBuiltinElements.Button());
        builtins.add(new JQuickBIAstBuiltinElements.Checkbox());
        builtins.add(new JQuickBIAstBuiltinElements.ComboBoxField());
        builtins.add(new JQuickBIAstBuiltinElements.TextArea());
        builtins.add(new JQuickBIAstBuiltinElements.AreaBreak());
        builtins.add(new JQuickBIAstBuiltinElements.HtmlPageBreak());
        builtins.add(new JQuickBIAstBuiltinElements.LineSeparator());
        builtins.add(new JQuickBIAstBuiltinElements.Template());
        for (JQuickElementDefinition definition : builtins) {
            register(toDefinition(definition), priorityOf(definition));
        }
    }
}
