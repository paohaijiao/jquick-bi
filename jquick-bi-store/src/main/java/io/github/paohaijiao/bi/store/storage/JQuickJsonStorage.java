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

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON 文件存储。按命名空间分目录，写入使用临时文件加原子替换。
 */
@Priority(100)
public final class JQuickJsonStorage extends JQuickAbstractStorage {

    public static final String BACKEND_TYPE = "json";

    public static final String DIRECTORY_PROPERTY = "jquick.bi.store.json.dir";

    private static final String SUFFIX = ".json";

    private final File baseDirectory;

    /**
     * 使用默认目录创建存储。
     */
    public JQuickJsonStorage() {
        this(defaultDirectory());
    }

    /**
     * 使用指定目录创建存储
     */
    public JQuickJsonStorage(File baseDirectory) {
        if (baseDirectory == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "JSON 存储目录不能为 null");
        }
        this.baseDirectory = baseDirectory.getAbsoluteFile();
    }

    private static File defaultDirectory() {
        String configured = System.getProperty(DIRECTORY_PROPERTY);
        if (configured != null && !configured.trim().isEmpty()) {
            return new File(configured);
        }
        return new File(System.getProperty("java.io.tmpdir"), "jquick-bi-store/json");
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
        JQuickFileSupport.writeAtomic(documentFile(namespace, key), JQuickDocumentCodec.toJson(document));
    }

    @Override
    protected Map<String, Object> doLoad(String namespace, String key) {
        File file = documentFile(namespace, key);
        if (!file.isFile()) {
            return null;
        }
        return JQuickDocumentCodec.fromJson(JQuickFileSupport.readText(file));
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
                File namespace = new File(directory, JQuickStoreKeys.encode(entry.getNamespace()));
                File target = new File(namespace, JQuickStoreKeys.encode(entry.getKey()) + SUFFIX);
                JQuickFileSupport.writeAtomic(target, JQuickDocumentCodec.toJson(entry.getContent()));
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
