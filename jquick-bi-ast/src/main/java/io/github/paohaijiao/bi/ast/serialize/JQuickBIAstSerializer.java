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
package io.github.paohaijiao.bi.ast.serialize;

import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementDefinition;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstElementRegistry;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstStyleProperty;
import io.github.paohaijiao.bi.ast.constraint.JQuickBIAstStyleRegistry;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstAttributeIsolation;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstElementIsolation;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstLicenseGuard;
import io.github.paohaijiao.bi.ast.node.*;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.*;
import java.util.regex.Pattern;

/**
 * AST 序列化器。输出过程不修改节点状态。
 */
public final class JQuickBIAstSerializer {

    private static final Pattern SAFE_TAG = Pattern.compile("^[A-Za-z][A-Za-z0-9:\\-]*$");

    private static final List<String> ATTRIBUTE_ORDER = Collections.unmodifiableList(Arrays.asList(
            "id", "class", "name", "type", "src", "href", "alt", "title",
            "width", "height", "colspan", "rowspan", "style"));

    private JQuickBIAstSerializer() {
    }

    /**
     * 使用默认配置序列化节点
     */
    public static String render(JQuickHtmlNode node) {
        return render(node, null, JQuickBIAstSerializerConfig.defaultConfig());
    }

    /**
     * 使用指定上下文和配置序列化节点
     */
    public static String render(JQuickHtmlNode node, JQuickBIContext context, JQuickBIAstSerializerConfig config) {
        StringBuilder out = new StringBuilder();
        render(node, out, context, config);
        return out.toString();
    }

    /**
     * 把序列化结果写入缓冲区
     */
    public static void render(JQuickHtmlNode node, StringBuilder out, JQuickBIContext context, JQuickBIAstSerializerConfig config) {
        if (node == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "AST 节点不能为 null");
        }
        if (out == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "输出缓冲区不能为 null");
        }
        JQuickBIAstSerializerConfig safeConfig = config == null ? JQuickBIAstSerializerConfig.defaultConfig() : config;
        writeNode(out, node, context, safeConfig, 0);
    }

    /**
     * 返回格式化后的 HTML
     */
    public static String toPrettyString(JQuickHtmlNode node, JQuickBIContext context, JQuickBIAstSerializerConfig config) {
        JQuickBIAstSerializerConfig pretty = JQuickBIAstSerializerConfig.builder()
                .mode(config == null ? JQuickBIAstHtmlMode.HTML5 : config.getMode())
                .pretty(true)
                .indent(config == null ? "  " : config.getIndent())
                .elementIsolation(config == null ? JQuickBIAstElementIsolation.FALLBACK : config.getElementIsolation())
                .attributeIsolation(config == null ? JQuickBIAstAttributeIsolation.DROP : config.getAttributeIsolation())
                .placeholder(config == null ? "功能不可用" : config.getPlaceholder())
                .build();
        return render(node, context, pretty);
    }

    private static void writeNode(StringBuilder out, JQuickHtmlNode node, JQuickBIContext context, JQuickBIAstSerializerConfig config, int depth) {
        if (!JQuickBIAstLicenseGuard.beforeRender(node, context)) {
            return;
        }
        if (node instanceof JQuickBIAstHtmlDocument) {
            writeDocument(out, (JQuickBIAstHtmlDocument) node, context, config, depth);
        } else if (node instanceof JQuickBIAstElement) {
            writeElement(out, (JQuickBIAstElement) node, context, config, depth);
        } else if (node instanceof JQuickBIAstText) {
            escapeText(out, ((JQuickBIAstText) node).getText());
        } else if (node instanceof JQuickBIAstComment) {
            writeComment(out, ((JQuickBIAstComment) node).getContent());
        } else if (node instanceof JQuickBIAstRaw) {
            out.append(((JQuickBIAstRaw) node).getHtml());
        } else if (node instanceof JQuickBIAstFragment || node instanceof JQuickBIAstNode) {
            for (JQuickHtmlNode child : ((JQuickBIAstNode) node).getChildren()) {
                writeNode(out, child, context, config, depth);
            }
        } else {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "不支持的 AST 节点类型: " + node.getClass().getName());
        }
    }

    private static void writeDocument(StringBuilder out, JQuickBIAstHtmlDocument document, JQuickBIContext context, JQuickBIAstSerializerConfig config, int depth) {
        boolean pretty = config.isPretty();
        out.append("<!DOCTYPE html>");
        newline(out, config, depth);
        out.append("<html>");
        newline(out, config, depth + 1);
        out.append("<head>");
        newline(out, config, depth + 2);
        writeSimpleTag(out, "meta", Collections.singletonMap("charset", "UTF-8"),
                config, depth + 2, true);
        newline(out, config, depth + 2);
        out.append("<title>");
        escapeText(out, document.getTitle());
        out.append("</title>");
        for (String entry : document.getSourceEntries()) {
            newline(out, config, depth + 2);
            Map<String, Object> attributes = new LinkedHashMap<String, Object>();
            attributes.put("src", entry);
            writeSimpleTag(out, "script", attributes, config, depth + 2, false);
        }
        newline(out, config, depth + 1);
        out.append("</head>");
        newline(out, config, depth + 1);
        out.append("<body>");
        for (JQuickHtmlNode child : document.getBodyNodes()) {
            newline(out, config, depth + 2);
            writeNode(out, child, context, config, depth + 2);
        }
        newline(out, config, depth + 1);
        out.append("</body>");
        newline(out, config, depth);
        out.append("</html>");
    }

    private static void writeElement(StringBuilder out, JQuickBIAstElement element, JQuickBIContext context, JQuickBIAstSerializerConfig config, int depth) {
        if (element.isCreationBlocked()) {
            writeCreationBlocked(out, element, config, depth);
            return;
        }
        JQuickBIAstElementDefinition definition = element.getDefinition();
        JQuickFeatureKey featureKey = definition.getFeatureKey();
        if (!JQuickBIAstLicenseGuard.isAllowed(featureKey, context)) {
            writeIsolatedElement(out, element, definition, featureKey, config, depth);
            return;
        }
        Map<String, Object> attributes = licensedAttributes(element, context, config);
        if (attributes == null) {
            return;
        }
        String tag = element.getTag();
        boolean selfClosing = definition.isSelfClosing();
        writeStartTag(out, tag, attributes, config, selfClosing);
        if (selfClosing) {
            return;
        }
        List<JQuickHtmlNode> children = licensedChildren(element, context, config);
        if (children.isEmpty()) {
            out.append("</").append(tag).append('>');
            return;
        }
        boolean inline = true;
        for (JQuickHtmlNode child : children) {
            if (child instanceof JQuickBIAstElement || child instanceof JQuickBIAstFragment
                    || child instanceof JQuickBIAstHtmlDocument) {
                inline = false;
                break;
            }
        }
        if (inline) {
            for (JQuickHtmlNode child : children) {
                writeNode(out, child, context, config, depth);
            }
        } else {
            for (JQuickHtmlNode child : children) {
                newline(out, config, depth + 1);
                writeNode(out, child, context, config, depth + 1);
            }
            newline(out, config, depth);
        }
        out.append("</").append(tag).append('>');
    }

    private static Map<String, Object> licensedAttributes(JQuickBIAstElement element, JQuickBIContext context, JQuickBIAstSerializerConfig config) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (Map.Entry<String, Object> entry : element.getAttributes().entrySet()) {
            String name = entry.getKey();
            JQuickAttributeDefinition definition = element.getDefinition().getAttributeDefinition(name);
            if (definition == null) {
                definition = new JQuickAttributeDefinition(name, "string");
            }
            if (!JQuickBIAstLicenseGuard.beforeSetAttribute(definition, context)
                    || !JQuickBIAstLicenseGuard.isAllowed(definition.getFeatureKey(), context)) {
                if (blockAttribute(element, definition.getFeatureKey(), config)) {
                    return null;
                }
                continue;
            }
            result.put(name, entry.getValue());
        }
        Map<String, Object> allowedStyles = new LinkedHashMap<String, Object>();
        for (Map.Entry<String, Object> entry : element.getStyles().entrySet()) {
            JQuickBIAstStyleProperty property = JQuickBIAstStyleRegistry.get(entry.getKey());
            if (property == null) {
                continue;
            }
            if (!JQuickBIAstLicenseGuard.isAllowed(property.getFeatureKey(), context)) {
                if (blockAttribute(element, property.getFeatureKey(), config)) {
                    return null;
                }
                continue;
            }
            allowedStyles.put(entry.getKey(), entry.getValue());
        }
        String css = styleText(allowedStyles);
        if (!css.isEmpty()) {
            result.put("style", css);
        }
        return result;
    }

    private static String styleText(Map<String, Object> styles) {
        StringBuilder out = new StringBuilder();
        List<String> names = new ArrayList<String>(styles.keySet());
        final List<String> registryOrder = JQuickBIAstStyleRegistry.names();
        Collections.sort(names, (left, right) -> {
            int leftIndex = registryOrder.indexOf(left);
            int rightIndex = registryOrder.indexOf(right);
            if (leftIndex < 0 && rightIndex < 0) {
                return left.compareTo(right);
            }
            if (leftIndex < 0) {
                return 1;
            }
            if (rightIndex < 0) {
                return -1;
            }
            return Integer.compare(leftIndex, rightIndex);
        });
        for (String name : names) {
            Object value = styles.get(name);
            if (value == null) {
                continue;
            }
            JQuickBIAstStyleProperty property = JQuickBIAstStyleRegistry.get(name);
            if (property == null) {
                continue;
            }
            if (out.length() > 0) {
                out.append(';');
            }
            out.append(property.getCssName()).append(':')
                    .append(JQuickBIAstStyleRegistry.valueText(value));
        }
        return out.toString();
    }

    private static boolean blockAttribute(JQuickBIAstElement element, JQuickFeatureKey featureKey, JQuickBIAstSerializerConfig config) {
        JQuickBIAstAttributeIsolation strategy = config.getAttributeIsolation();
        JQuickBIAstLicenseGuard.onBlocked(featureKey, element.getContext(),
                "attribute-" + strategy.name().toLowerCase(Locale.ROOT));
        if (strategy == JQuickBIAstAttributeIsolation.THROW) {
            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED,
                    "属性未授权: " + (featureKey == null ? "unknown" : featureKey.getKey()));
        }
        if (strategy == JQuickBIAstAttributeIsolation.PLACEHOLDER) {
            // 占位属性只保留固定标记，不携带被隔离的属性信息。
        }
        return false;
    }

    private static List<JQuickHtmlNode> licensedChildren(JQuickBIAstElement element, JQuickBIContext context, JQuickBIAstSerializerConfig config) {
        List<JQuickHtmlNode> result = new ArrayList<JQuickHtmlNode>();
        for (JQuickHtmlNode child : element.getChildren()) {
            try {
                if (child instanceof JQuickBIAstElement) {
                    JQuickBIAstElementRegistry.validateChild(element.getTag(),
                            ((JQuickBIAstElement) child).getTag());
                } else if (child instanceof JQuickBIAstText) {
                    JQuickBIAstElementRegistry.validateText(element.getTag(),
                            ((JQuickBIAstText) child).getText());
                } else if ((child instanceof JQuickBIAstRaw || child instanceof JQuickBIAstComment)
                        && ("svg".equals(element.getTag()) || "tree".equals(element.getTag())
                        || "htmlPageBreak".equals(element.getTag()))) {
                    continue;
                }
            } catch (JQuickBIException failure) {
                continue;
            }
            result.add(child);
        }
        return result;
    }

    private static void writeCreationBlocked(StringBuilder out, JQuickBIAstElement element, JQuickBIAstSerializerConfig config, int depth) {
        if (element.isSkipped()) {
            return;
        }
        String tag = element.getFallbackTag();
        if (tag == null || tag.isEmpty()) {
            return;
        }
        writeStartTag(out, tag, Collections.<String, Object>emptyMap(), config, false);
        if ("p".equals(tag) && element.isCreationPlaceholder()) {
            escapeText(out, config.getPlaceholder());
        }
        out.append("</").append(tag).append('>');
    }

    private static void writeIsolatedElement(StringBuilder out, JQuickBIAstElement element, JQuickBIAstElementDefinition definition, JQuickFeatureKey featureKey, JQuickBIAstSerializerConfig config, int depth) {
        JQuickBIAstElementIsolation strategy = config.getElementIsolation();
        JQuickBIAstLicenseGuard.onBlocked(featureKey, element.getContext(),
                "element-" + strategy.name().toLowerCase(Locale.ROOT));
        if (strategy == JQuickBIAstElementIsolation.THROW) {
            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "元素未授权: " + element.getTag());
        }
        if (strategy == JQuickBIAstElementIsolation.PLACEHOLDER) {
            writeStartTag(out, "p", Collections.<String, Object>emptyMap(), config, false);
            escapeText(out, config.getPlaceholder());
            out.append("</p>");
            return;
        }
        if (strategy == JQuickBIAstElementIsolation.FALLBACK && definition.getFallbackTag() != null) {
            writeStartTag(out, definition.getFallbackTag(), Collections.<String, Object>emptyMap(), config, false);
            out.append("</").append(definition.getFallbackTag()).append('>');
        }
    }

    private static void writeStartTag(StringBuilder out, String tag, Map<String, Object> attributes,
                                      JQuickBIAstSerializerConfig config, boolean selfClosing) {
        if (!SAFE_TAG.matcher(tag).matches()) {
            throw JQuickBIException.of(JQuickErrorCode.HTML_SERIALIZE_FAILED, "标签名不合法: " + tag);
        }
        out.append('<').append(tag);
        for (String name : orderedAttributeNames(attributes)) {
            Object value = attributes.get(name);
            if (isBooleanAttribute(name) && value instanceof Boolean && !((Boolean) value).booleanValue()) {
                continue;
            }
            out.append(' ').append(name);
            if (config.getMode() == JQuickBIAstHtmlMode.XHTML) {
                out.append("=\"");
                if (isBooleanAttribute(name) && value instanceof Boolean) {
                    out.append(name);
                } else {
                    escapeAttribute(out, attributeText(value));
                }
                out.append('"');
            } else if (!(value instanceof Boolean) || !isBooleanAttribute(name)) {
                out.append("=\"");
                escapeAttribute(out, attributeText(value));
                out.append('"');
            }
        }
        if (selfClosing) {
            out.append(config.getMode() == JQuickBIAstHtmlMode.XHTML ? " />" : ">");
        } else {
            out.append('>');
        }
    }

    private static void writeSimpleTag(StringBuilder out, String tag, Map<String, Object> attributes, JQuickBIAstSerializerConfig config, int depth, boolean selfClosing) {
        writeStartTag(out, tag, attributes, config, selfClosing);
        if (!selfClosing) {
            out.append("</").append(tag).append('>');
        }
    }

    private static String attributeText(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue() ? "true" : "false";
        }
        return String.valueOf(value);
    }

    private static boolean isBooleanAttribute(String name) {
        return "checked".equals(name) || "disabled".equals(name) || "readonly".equals(name);
    }

    private static List<String> orderedAttributeNames(Map<String, Object> attributes) {
        List<String> names = new ArrayList<String>(attributes.keySet());
        Collections.sort(names, (left, right) -> {
            int leftIndex = ATTRIBUTE_ORDER.indexOf(left);
            int rightIndex = ATTRIBUTE_ORDER.indexOf(right);
            if (leftIndex >= 0 && rightIndex >= 0) {
                return Integer.compare(leftIndex, rightIndex);
            }
            if (leftIndex >= 0) {
                return -1;
            }
            if (rightIndex >= 0) {
                return 1;
            }
            return left.compareTo(right);
        });
        return names;
    }

    private static void newline(StringBuilder out, JQuickBIAstSerializerConfig config, int depth) {
        if (!config.isPretty()) {
            return;
        }
        out.append('\n');
        for (int i = 0; i < depth; i++) {
            out.append(config.getIndent());
        }
    }

    private static void escapeText(StringBuilder out, String text) {
        if (text == null) {
            return;
        }
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '&':
                    out.append("&amp;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                default:
                    out.append(ch);
            }
        }
    }

    private static void escapeAttribute(StringBuilder out, String text) {
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '&':
                    out.append("&amp;");
                    break;
                case '"':
                    out.append("&quot;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                case '\'':
                    out.append("&#39;");
                    break;
                default:
                    out.append(ch);
            }
        }
    }

    private static void writeComment(StringBuilder out, String content) {
        String safe = content == null ? "" : content.replace("--", "- -").replace(">", "&gt;");
        out.append("<!--").append(safe).append("-->");
    }
}
