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
package io.github.paohaijiao.bi.server.http.routing;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.JQuickHttpHandler;
import io.github.paohaijiao.bi.server.http.JQuickHttpInterceptor;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;
import io.github.paohaijiao.bi.server.http.session.JQuickSessionManager;
import lombok.Data;

import java.util.*;

/**
 * 轻量路由。支持精确路径与前缀路径，并挂载拦截器链。
 */
@Data
public class JQuickRouter {

    private final JQuickServerConfig config;

    private final JQuickSessionManager sessionManager;

    private final Map<String, JQuickHttpHandler> handlers = new LinkedHashMap<String, JQuickHttpHandler>();

    private final List<JQuickHttpInterceptor> interceptors = new ArrayList<JQuickHttpInterceptor>();

    public JQuickRouter(JQuickServerConfig config, JQuickSessionManager sessionManager) {
        if (config == null || sessionManager == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "服务配置与会话管理器不能为 null");
        }
        this.config = config;
        this.sessionManager = sessionManager;
    }

    private static String key(String method, String path) {
        return method + " " + path;
    }

    /**
     * 注册精确路径处理器。
     */
    public void register(String method, String path, JQuickHttpHandler handler) {
        if (method == null || path == null || handler == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "路由参数不能为空");
        }
        handlers.put(key(method.toUpperCase(Locale.ROOT), path), handler);
    }

    public void addInterceptor(JQuickHttpInterceptor interceptor) {
        if (interceptor == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "拦截器不能为 null");
        }
        interceptors.add(interceptor);
    }

    public List<JQuickHttpInterceptor> getInterceptors() {
        return Collections.unmodifiableList(interceptors);
    }

    /**
     * 分发请求。拦截器可短路请求；异常统一转换为错误响应。
     */
    public JQuickHttpResponse route(JQuickHttpRequest request) {
        if (request == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "请求不能为 null");
        }
        JQuickHttpResponse response;
        try {
            String path = normalize(request);
            request.setPath(path);
            JQuickBISession session = sessionManager.get(request.cookie(config.getSessionCookieName()));
            request.getAttributes().put("session", session);
            for (JQuickHttpInterceptor interceptor : interceptors) {
                JQuickHttpResponse shortCircuit = interceptor.before(request);
                if (shortCircuit != null) {
                    response = shortCircuit;
                    applyAfter(request, response);
                    return response;
                }
            }
            JQuickHttpHandler handler = find(request.getMethod(), path);
            response = handler == null ? JQuickHttpResponse.error(404, "BI-HTTP-404", "路径不存在: " + path) : handler.handle(request);
            if (response == null) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "路由处理器返回空响应");
            }
        } catch (JQuickBIException failure) {
            response = JQuickHttpResponse.of(failure);
        } catch (RuntimeException failure) {
            response = JQuickHttpResponse.error(500, "BI-HTTP-500", "服务处理失败");
        }
        applyAfter(request, response);
        return response;
    }

    private void applyAfter(JQuickHttpRequest request, JQuickHttpResponse response) {
        for (int i = interceptors.size() - 1; i >= 0; i--) {
            try {
                interceptors.get(i).after(request, response);
            } catch (RuntimeException ignored) {
                // 后置处理失败不影响已生成的响应
            }
        }
    }

    private JQuickHttpHandler find(String method, String path) {
        String verb = method == null ? "GET" : method.toUpperCase(Locale.ROOT);
        JQuickHttpHandler exact = handlers.get(key(verb, path));
        if (exact != null) {
            return exact;
        }
        String bestPath = null;
        JQuickHttpHandler best = null;
        for (Map.Entry<String, JQuickHttpHandler> entry : handlers.entrySet()) {
            String pattern = entry.getKey();
            if (!pattern.startsWith(verb + " ") || !pattern.endsWith("/*")) {
                continue;
            }
            String prefix = pattern.substring(verb.length() + 1, pattern.length() - 2);
            if (path.startsWith(prefix) && (bestPath == null || prefix.length() > bestPath.length())) {
                bestPath = prefix;
                best = entry.getValue();
            }
        }
        return best;
    }

    private String normalize(JQuickHttpRequest request) {
        String uri = request.getUri() == null ? request.getPath() : request.getUri();
        if (uri == null || uri.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "请求路径不能为空");
        }
        int question = uri.indexOf('?');
        String path = question >= 0 ? uri.substring(0, question) : uri;
        if (path.contains("..") || path.contains("\\")) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "请求路径非法: " + path);
        }
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        String context = config.getContextPath();
        if (!"/".equals(context)) {
            if (path.equals(context)) {
                path = "";
            } else if (path.startsWith(context + "/")) {
                path = path.substring(context.length());
            } else {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "请求不属于当前项目路径: " + path);
            }
        }
        if (path.isEmpty() || "/".equals(path)) {
            path = config.getWelcomePage();
        }
        return path;
    }
}
