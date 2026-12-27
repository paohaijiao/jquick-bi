/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.query.xml;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 读取并校验 XML 查询配置。解析时禁用外部实体。
 */
public final class JQuickBIQueryXmlLoader {

    private JQuickBIQueryXmlLoader() {
    }

    public static Map<String, JQuickBIQueryDefinition> load(InputStream input) {
        if (input == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "XML 配置流不能为 null");
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(input);
            Element root = document.getDocumentElement();
            if (root == null || !"queries".equals(root.getTagName())) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "XML 根节点必须为 queries");
            }
            Map<String, JQuickBIQueryDefinition> definitions =
                    new LinkedHashMap<String, JQuickBIQueryDefinition>();
            NodeList nodes = root.getElementsByTagName("query");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element element = (Element) nodes.item(i);
                String id = attribute(element, "id");
                String dataSourceId = attribute(element, "dataSourceId");
                String sql = childText(element, "sql");
                if (id.isEmpty() || dataSourceId.isEmpty() || sql.isEmpty()) {
                    throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                            "查询定义缺少 id、dataSourceId 或 sql");
                }
                long version = parseVersion(element.getAttribute("version"));
                List<String> variables = new ArrayList<String>();
                NodeList variableNodes = element.getElementsByTagName("variable");
                for (int j = 0; j < variableNodes.getLength(); j++) {
                    String name = attribute((Element) variableNodes.item(j), "name");
                    if (name.isEmpty() || !name.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
                        throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                                "查询变量名不合法: " + name);
                    }
                    variables.add(name);
                }
                definitions.put(id, new JQuickBIQueryDefinition(
                        id, dataSourceId, sql, version, variables));
            }
            return definitions;
        } catch (ParserConfigurationException error) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "XML 解析器不可用");
        } catch (SAXException error) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED,
                    "XML 配置解析失败: " + error.getMessage());
        } catch (IOException error) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED,
                    "XML 配置读取失败: " + error.getMessage());
        }
    }

    private static String attribute(Element element, String name) {
        return element.hasAttribute(name) ? element.getAttribute(name).trim() : "";
    }

    private static String childText(Element element, String tag) {
        NodeList nodes = element.getElementsByTagName(tag);
        if (nodes.getLength() == 0) {
            return "";
        }
        return nodes.item(0).getTextContent() == null
                ? "" : nodes.item(0).getTextContent().trim();
    }

    private static long parseVersion(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException error) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "查询版本号不合法: " + text);
        }
    }
}
