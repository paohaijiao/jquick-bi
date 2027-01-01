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
package io.github.paohaijiao.bi.server.http.handler;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.JQuickHttpHandler;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 静态资源处理器。按配置映射提供文件，并阻止目录穿越。
 */
public class JQuickStaticResourceHandler implements JQuickHttpHandler {

    private static final Map<String, String> MIME = new HashMap<String, String>();

    static {
        MIME.put("css", "text/css; charset=UTF-8");
        MIME.put("js", "application/javascript; charset=UTF-8");
        MIME.put("json", "application/json; charset=UTF-8");
        MIME.put("html", "text/html; charset=UTF-8");
        MIME.put("png", "image/png");
        MIME.put("jpg", "image/jpeg");
        MIME.put("jpeg", "image/jpeg");
        MIME.put("gif", "image/gif");
        MIME.put("svg", "image/svg+xml");
        MIME.put("ico", "image/x-icon");
    }

    private final Path root;
    private final String mapping;

    public JQuickStaticResourceHandler(JQuickServerConfig config) {
        if (config == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "服务配置不能为 null");
        }
        this.root = Paths.get(config.getStaticDir()).toAbsolutePath().normalize();
        this.mapping = config.getStaticMapping();
    }

    private static String mime(String path) {
        int dot = path.lastIndexOf('.');
        String extension = dot < 0 ? "" : path.substring(dot + 1).toLowerCase();
        return MIME.containsKey(extension) ? MIME.get(extension) : "application/octet-stream";
    }

    @Override
    public JQuickHttpResponse handle(JQuickHttpRequest request) {
        String path = request.getPath();
        if (path == null || !path.startsWith(mapping + "/")) {
            return JQuickHttpResponse.error(404, "BI-HTTP-404", "静态资源不存在");
        }
        String relative = path.substring(mapping.length() + 1);
        Path target = root.resolve(relative).normalize();
        if (!target.startsWith(root) || !Files.isRegularFile(target)) {
            return JQuickHttpResponse.error(404, "BI-HTTP-404", "静态资源不存在");
        }
        try {
            JQuickHttpResponse response = new JQuickHttpResponse();
            response.setBody(Files.readAllBytes(target));
            response.header("Content-Type", mime(relative));
            response.header("Cache-Control", "public, max-age=3600");
            return response;
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "静态资源读取失败: " + relative);
        }
    }
}
