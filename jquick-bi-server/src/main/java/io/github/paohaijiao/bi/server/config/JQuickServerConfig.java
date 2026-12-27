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
import lombok.Data;

import java.util.Map;

/**
 * JDK HttpServer 容器配置。
 */
@Data
public class JQuickServerConfig {

    private String host = "0.0.0.0";

    private int port = 8080;

    private String contextPath = "/bi";

    private int backlog = 128;

    private int corePoolSize = 4;

    private int maxPoolSize = 16;

    private int keepAliveSeconds = 60;

    private int workQueueCapacity = 256;

    private String threadNamePrefix = "jquick-bi-http-";

    private int connectTimeoutMillis = 5000;

    private long maxRequestSize = 1048576L;

    private boolean gzipEnabled;

    private String staticDir = "static";

    private String staticMapping = "/static";

    private int sessionTimeoutSeconds = 1800;

    private String sessionCookieName = "JQUICK_BI_SESSION";

    private String defaultEncoding = "UTF-8";

    private String welcomePage = "/index.html";

    private String sourceCodeUrl = "https://github.com/paohaijiao/jquick-bi";

    public JQuickServerConfig() {
    }

    /**
     * 从配置映射构造并校验服务配置。
     *
     * @param values 配置值，键名与字段名一致
     * @return 服务配置
     */
    public static JQuickServerConfig fromMap(Map<String, Object> values) {
        JQuickServerConfig config = new JQuickServerConfig();
        if (values == null || values.isEmpty()) {
            config.validate();
            return config;
        }
        config.host = string(values, "host", config.host);
        config.port = integer(values, "port", config.port, 1, 65535);
        config.contextPath = contextPath(values, "contextPath", config.contextPath);
        config.backlog = integer(values, "backlog", config.backlog, 1, 65535);
        config.corePoolSize = integer(values, "corePoolSize", config.corePoolSize, 1, 1024);
        config.maxPoolSize = integer(values, "maxPoolSize", config.maxPoolSize, 1, 4096);
        config.keepAliveSeconds = integer(values, "keepAliveSeconds", config.keepAliveSeconds, 1, 86400);
        config.workQueueCapacity = integer(values, "workQueueCapacity", config.workQueueCapacity, 1, 65536);
        config.threadNamePrefix = string(values, "threadNamePrefix", config.threadNamePrefix);
        config.connectTimeoutMillis = integer(values, "connectTimeoutMillis", config.connectTimeoutMillis, 1, 600000);
        config.maxRequestSize = longValue(values, "maxRequestSize", config.maxRequestSize, 1L);
        config.gzipEnabled = bool(values, "gzipEnabled", config.gzipEnabled);
        config.staticDir = string(values, "staticDir", config.staticDir);
        config.staticMapping = contextPath(values, "staticMapping", config.staticMapping);
        config.sessionTimeoutSeconds = integer(values, "sessionTimeoutSeconds", config.sessionTimeoutSeconds, 1, 86400);
        config.sessionCookieName = string(values, "sessionCookieName", config.sessionCookieName);
        config.defaultEncoding = string(values, "defaultEncoding", config.defaultEncoding);
        config.welcomePage = string(values, "welcomePage", config.welcomePage);
        config.sourceCodeUrl = string(values, "sourceCodeUrl", config.sourceCodeUrl);
        config.validate();
        return config;
    }

    private static JQuickBIException invalid(String message) {
        return JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, message);
    }

    private static String string(Map<String, Object> values, String key, String fallback) {
        Object value = values.get(key);
        return value == null ? fallback : String.valueOf(value);
    }

    private static String contextPath(Map<String, Object> values, String key, String fallback) {
        String value = string(values, key, fallback);
        if (!value.startsWith("/")) {
            value = "/" + value;
        }
        if (value.length() > 1 && value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private static int integer(Map<String, Object> values, String key,
                               int fallback, int min, int max) {
        Object value = values.get(key);
        if (value == null) {
            return fallback;
        }
        int parsed;
        try {
            parsed = Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException failure) {
            throw invalid("配置项不是整数: " + key + "=" + value);
        }
        if (parsed < min || parsed > max) {
            throw invalid("配置项超出范围: " + key + "=" + parsed);
        }
        return parsed;
    }

    private static long longValue(Map<String, Object> values, String key,
                                  long fallback, long min) {
        Object value = values.get(key);
        if (value == null) {
            return fallback;
        }
        long parsed;
        try {
            parsed = Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException failure) {
            throw invalid("配置项不是整数: " + key + "=" + value);
        }
        if (parsed < min) {
            throw invalid("配置项超出范围: " + key + "=" + parsed);
        }
        return parsed;
    }

    private static boolean bool(Map<String, Object> values, String key, boolean fallback) {
        Object value = values.get(key);
        return value == null ? fallback : Boolean.parseBoolean(String.valueOf(value));
    }

    /**
     * 校验配置中的非法值。
     */
    public void validate() {
        if (host == null || host.trim().isEmpty()) {
            throw invalid("服务监听地址不能为空");
        }
        if (port < 1 || port > 65535) {
            throw invalid("服务端口超出范围: " + port);
        }
        if (!contextPath.matches("/[A-Za-z0-9_\\-/]*") || contextPath.contains("..")) {
            throw invalid("项目路径非法: " + contextPath);
        }
        if (backlog <= 0 || corePoolSize <= 0 || maxPoolSize <= 0
                || keepAliveSeconds <= 0 || workQueueCapacity <= 0) {
            throw invalid("线程池参数必须大于 0");
        }
        if (maxPoolSize < corePoolSize) {
            throw invalid("最大线程数不能小于核心线程数");
        }
        if (connectTimeoutMillis <= 0 || maxRequestSize <= 0 || sessionTimeoutSeconds <= 0) {
            throw invalid("连接、请求与会话参数必须大于 0");
        }
        if (threadNamePrefix == null || threadNamePrefix.trim().isEmpty()
                || sessionCookieName == null || sessionCookieName.trim().isEmpty()
                || defaultEncoding == null || defaultEncoding.trim().isEmpty()) {
            throw invalid("线程名、会话 Cookie 名与编码不能为空");
        }
        if (sourceCodeUrl == null || sourceCodeUrl.trim().isEmpty()) {
            throw invalid("源码获取入口地址不能为空");
        }
    }

}
