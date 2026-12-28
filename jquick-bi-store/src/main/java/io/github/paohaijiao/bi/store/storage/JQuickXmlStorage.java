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
package io.github.paohaijiao.bi.store.storage;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * XML 文件存储。使用 JDK DOM 读写，文档正文以 JSON 文本保存。
 */
@Priority(200)
public final class JQuickXmlStorage extends JQuickAbstractStorage {

    public static final String BACKEND_TYPE = "xml";

    public static final String DIRECTORY_PROPERTY = "jquick.bi.store.xml.dir";

    private static final String SUFFIX = ".xml";

    private final File baseDirectory;

    /**
     * 使用默认目录创建存储
     */
    public JQuickXmlStorage() {
        this(defaultDirectory());
    }

    /**
     * 使用指定目录创建存储
     */
    public JQuickXmlStorage(File baseDirectory) {
        if (baseDirectory == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "XML 存储目录不能为 null");
        }
        this.baseDirectory = baseDirectory.getAbsoluteFile();
    }

    private static File defaultDirectory() {
        String configured = System.getProperty(DIRECTORY_PROPERTY);
        if (configured != null && !configured.trim().isEmpty()) {
            return new File(configured);
        }
        return new File(System.getProperty("java.io.tmpdir"), "jquick-bi-store/xml");
    }

    private static Document newDocument() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.newDocument();
    }

    private static Document parse(byte[] content) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(content));
            Element root = document.getDocumentElement();
            if (root == null || !"jquickStore".equals(root.getTagName())) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "XML 根节点非法");
            }
            return document;
        } catch (RuntimeException failure) {
            throw failure;
        } catch (Exception failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "XML 文档解析失败: " + failure.getMessage(), failure);
        }
    }

    private static void appendEntry(Document xml, Element root, String key, String content) {
        Element entry = xml.createElement("entry");
        entry.setAttribute("key", key);
        Element body = xml.createElement("content");
        body.setTextContent(content);
        entry.appendChild(body);
        root.appendChild(entry);
    }

    private static String text(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "XML 缺少 " + tag + " 节点");
        }
        return nodes.item(0).getTextContent();
    }

    private static String serialize(Document xml) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "no");
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(xml), new StreamResult(writer));
        return writer.toString();
    }

    private static boolean isTemporary(String name) {
        return name.contains(".staging-") || name.contains(".backup-") || name.startsWith(".jquick-bi-");
    }

    @Override
    protected String backendType() {
        return BACKEND_TYPE;
    }

    @Override
    protected void doSave(String namespace, String key, Map<String, Object> document) {
        try {
            Document xml = newDocument();
            Element root = xml.createElement("jquickStore");
            root.setAttribute("format", JQuickStoreBackup.FORMAT);
            root.setAttribute("version", String.valueOf(JQuickStoreBackup.CURRENT_VERSION));
            xml.appendChild(root);
            appendEntry(xml, root, key, JQuickDocumentCodec.toJson(document));
            JQuickFileSupport.writeAtomic(documentFile(namespace, key), serialize(xml));
        } catch (RuntimeException failure) {
            throw failure;
        } catch (Exception failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "XML 文档写入失败: " + key, failure);
        }
    }

    @Override
    protected Map<String, Object> doLoad(String namespace, String key) {
        File file = documentFile(namespace, key);
        if (!file.isFile()) {
            return null;
        }
        Document xml = parse(JQuickFileSupport.readText(file).getBytes(StandardCharsets.UTF_8));
        NodeList entries = xml.getDocumentElement().getElementsByTagName("entry");
        if (entries.getLength() == 0) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "XML 文档缺少 entry 节点");
        }
        Element entry = (Element) entries.item(0);
        return JQuickDocumentCodec.fromJson(text(entry, "content"));
    }

    @Override
    protected void doDelete(String namespace, String key) {
        JQuickFileSupport.deleteQuietly(documentFile(namespace, key));
    }

    @Override
    protected boolean doExists(String namespace, String key) {
        return documentFile(namespace, key).isFile();
    }

    @Override
    protected List<String> doList(String namespace) {
        File directory = namespaceDirectory(namespace);
        List<String> keys = new ArrayList<String>();
        if (!directory.isDirectory()) {
            return keys;
        }
        File[] files = directory.listFiles();
        if (files == null) {
            return keys;
        }
        for (File file : files) {
            String name = file.getName();
            if (file.isFile() && name.endsWith(SUFFIX)) {
                keys.add(JQuickStoreKeys.decode(name.substring(0, name.length() - SUFFIX.length())));
            }
        }
        return keys;
    }

    @Override
    protected Map<String, List<String>> doNamespaces() {
        Map<String, List<String>> result = new LinkedHashMap<String, List<String>>();
        if (!baseDirectory.isDirectory()) {
            return result;
        }
        File[] directories = baseDirectory.listFiles();
        if (directories == null) {
            return result;
        }
        for (File directory : directories) {
            if (!directory.isDirectory() || isTemporary(directory.getName())) {
                continue;
            }
            String namespace = JQuickStoreKeys.decode(directory.getName());
            result.put(namespace, doList(namespace));
        }
        return result;
    }

    @Override
    protected void doReplaceAll(final List<JQuickStoreBackup.Entry> entries) {
        JQuickFileSupport.replaceDirectory(baseDirectory, entries, new JQuickFileSupport.DirectoryWriter() {
            @Override
            public void write(File directory, JQuickStoreBackup.Entry entry) {
                try {
                    Document xml = newDocument();
                    Element root = xml.createElement("jquickStore");
                    root.setAttribute("format", JQuickStoreBackup.FORMAT);
                    root.setAttribute("version", String.valueOf(JQuickStoreBackup.CURRENT_VERSION));
                    xml.appendChild(root);
                    appendEntry(xml, root, entry.getKey(), JQuickDocumentCodec.toJson(entry.getContent()));
                    File namespace = new File(directory, JQuickStoreKeys.encode(entry.getNamespace()));
                    File target = new File(namespace, JQuickStoreKeys.encode(entry.getKey()) + SUFFIX);
                    JQuickFileSupport.writeAtomic(target, serialize(xml));
                } catch (RuntimeException failure) {
                    throw failure;
                } catch (Exception failure) {
                    throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "XML 备份恢复失败: " + entry.getKey(), failure);
                }
            }
        });
    }

    private File namespaceDirectory(String namespace) {
        return new File(baseDirectory, JQuickStoreKeys.encode(namespace));
    }

    private File documentFile(String namespace, String key) {
        return new File(namespaceDirectory(namespace), JQuickStoreKeys.encode(key) + SUFFIX);
    }
}
