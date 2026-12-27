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
package io.github.paohaijiao.bi.server.config;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickGlobalConfig;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import lombok.Data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局配置加载器。支持 properties 与 JSON 文件，并按环境变量覆盖。
 */
public final class JQuickConfigLoader {

    private static final String ENV_PREFIX = "JQUICK_BI_";

    private JQuickConfigLoader() {
    }

    /**
     * 从文件加载配置。
     */
    public static JQuickGlobalConfig load(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "配置文件路径不能为空");
        }
        String text;
        try {
            text = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "配置文件读取失败: " + path);
        }
        JQuickGlobalConfig config = path.toLowerCase().endsWith(".json") ? fromJson(text) : fromProperties(text);
        return validate(overlayEnvironment(config));
    }

    /**
     * 解析 properties 文本。键格式为 section.key。
     */
    public static JQuickGlobalConfig fromProperties(String text) {
        if (text == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "配置内容不能为 null");
        }
        Map<String, Map<String, Object>> sections = new LinkedHashMap<String, Map<String, Object>>();
        for (String rawLine : text.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("!")) {
                continue;
            }
            int separator = line.indexOf('=');
            if (separator < 0) {
                separator = line.indexOf(':');
            }
            if (separator <= 0) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "配置项格式非法: " + line);
            }
            String key = line.substring(0, separator).trim();
            int dot = key.indexOf('.');
            if (dot <= 0 || dot == key.length() - 1) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "配置项缺少分区: " + key);
            }
            String section = key.substring(0, dot);
            String property = key.substring(dot + 1);
            Map<String, Object> values = sections.get(section);
            if (values == null) {
                values = new LinkedHashMap<String, Object>();
                sections.put(section, values);
            }
            values.put(property, line.substring(separator + 1).trim());
        }
        JQuickGlobalConfig config = new JQuickGlobalConfig();
        config.setSections(sections);
        return config;
    }

    /**
     * 解析包含 sections 字段的 JSON 配置。
     */
    public static JQuickGlobalConfig fromJson(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "JSON 配置内容不能为空");
        }
        JQuickConfigDocument document = JQuickJsonUtils.fromJson(text, JQuickConfigDocument.class);
        if (document == null || document.getSections() == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "JSON 配置缺少 sections");
        }
        JQuickGlobalConfig config = new JQuickGlobalConfig();
        config.setSections(document.getSections());
        return config;
    }

    /**
     * 用环境变量覆盖已有配置。变量名形如 JQUICK_BI_SERVER_PORT。
     */
    public static JQuickGlobalConfig overlayEnvironment(JQuickGlobalConfig config) {
        if (config == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "全局配置不能为 null");
        }
        JQuickGlobalConfig result = new JQuickGlobalConfig();
        result.setSections(config.getSections());
        for (Map.Entry<String, String> entry : System.getenv().entrySet()) {
            String name = entry.getKey();
            if (!name.startsWith(ENV_PREFIX)) {
                continue;
            }
            String rest = name.substring(ENV_PREFIX.length());
            int split = rest.indexOf('_');
            if (split <= 0 || split == rest.length() - 1) {
                continue;
            }
            String section = rest.substring(0, split).toLowerCase();
            String property = rest.substring(split + 1).toLowerCase();
            Map<String, Object> values = new LinkedHashMap<String, Object>(result.getSection(section));
            boolean matched = false;
            for (String existing : values.keySet()) {
                if (existing.equalsIgnoreCase(property)) {
                    values.put(existing, entry.getValue());
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                values.put(property, entry.getValue());
            }
            result.setSection(section, values);
        }
        return result;
    }

    /**
     * 从全局配置中取服务配置并校验。
     */
    public static JQuickServerConfig serverConfig(JQuickGlobalConfig config) {
        if (config == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "全局配置不能为 null");
        }
        return JQuickServerConfig.fromMap(config.getSection(JQuickGlobalConfig.SECTION_SERVER));
    }

    /**
     * 校验全局配置结构与服务配置。
     */
    public static JQuickGlobalConfig validate(JQuickGlobalConfig config) {
        if (config == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "全局配置不能为 null");
        }
        for (Map.Entry<String, Map<String, Object>> entry : config.getSections().entrySet()) {
            if (entry.getKey() == null || entry.getKey().trim().isEmpty()) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "配置分区名称不能为空");
            }
            if (entry.getValue() == null) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "配置分区内容不能为 null: " + entry.getKey());
            }
        }
        serverConfig(config);
        return config;
    }

    /**
     * JSON 配置的文档表示。
     */
    @Data
    public static final class JQuickConfigDocument {

        private Map<String, Map<String, Object>> sections = new LinkedHashMap<String, Map<String, Object>>();

        public void setSections(Map<String, Map<String, Object>> sections) {
            this.sections = sections == null ? new LinkedHashMap<String, Map<String, Object>>() : new LinkedHashMap<String, Map<String, Object>>(sections);
        }
    }
}
