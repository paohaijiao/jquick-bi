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
package io.github.paohaijiao.bi.server.http.jdk;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.context.JQuickRequestContext;
import io.github.paohaijiao.bi.server.config.JQuickConfigStore;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.routing.JQuickRouter;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/**
 * JDK HttpServer 与内部路由之间的适配器。业务逻辑不依赖 HttpExchange。
 */
public class JQuickJdkHttpHandler implements HttpHandler {

    private final JQuickConfigStore configStore;

    private final JQuickRouter router;

    private final JQuickBIMetrics metrics;

    public JQuickJdkHttpHandler(JQuickConfigStore configStore, JQuickRouter router, JQuickBIMetrics metrics) {
        if (configStore == null || router == null || metrics == null) {
            throw new IllegalArgumentException("配置、路由与指标不能为 null");
        }
        this.configStore = configStore;
        this.router = router;
        this.metrics = metrics;
    }

    private static Map<String, String> headers(Headers source) {
        Map<String, String> result = new LinkedHashMap<String, String>();
        for (Map.Entry<String, List<String>> entry : source.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                result.put(entry.getKey().toLowerCase(Locale.ROOT), entry.getValue().get(0));
            }
        }
        return result;
    }

    private static Map<String, String> query(String rawQuery) {
        Map<String, String> result = new LinkedHashMap<String, String>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return result;
        }
        for (String pair : rawQuery.split("&")) {
            int index = pair.indexOf('=');
            String key = index < 0 ? pair : pair.substring(0, index);
            String value = index < 0 ? "" : pair.substring(index + 1);
            try {
                result.put(URLDecoder.decode(key, "UTF-8"), URLDecoder.decode(value, "UTF-8"));
            } catch (Exception failure) {
                result.put(key, value);
            }
        }
        return result;
    }

    private static byte[] readBody(HttpExchange exchange, long maxSize) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        long total = 0;
        try (InputStream in = exchange.getRequestBody()) {
            int count;
            while ((count = in.read(buffer)) >= 0) {
                total += count;
                if (total > maxSize) {
                    throw new IOException("请求体超过限制");
                }
                out.write(buffer, 0, count);
            }
        }
        return out.toByteArray();
    }

    private static String header(JQuickHttpRequest request, String name) {
        String value = request.header(name);
        return value == null || value.trim().isEmpty() ? null : value;
    }

    private static long parseTimeout(String value, long fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            long parsed = Long.parseLong(value);
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException failure) {
            return fallback;
        }
    }

    private static String remoteAddress(HttpExchange exchange) {
        InetSocketAddress address = exchange.getRemoteAddress();
        return address == null || address.getAddress() == null
                ? "" : address.getAddress().getHostAddress();
    }

    private static boolean requestAcceptsGzip(Headers headers) {
        String value = headers.getFirst("Accept-Encoding");
        return value != null && value.toLowerCase(Locale.ROOT).contains("gzip");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        long started = System.nanoTime();
        JQuickServerConfig config = JQuickServerConfig.fromMap(configStore.current().getSection("server"));
        JQuickHttpRequest request = toRequest(exchange, config);
        JQuickHttpResponse response = router.route(request);
        metrics.recordRequest(response.getStatus() < 400);
        write(exchange, response, config);
        metrics.recordRender(System.nanoTime() - started);
    }

    private JQuickHttpRequest toRequest(HttpExchange exchange, JQuickServerConfig config) throws IOException {
        JQuickHttpRequest request = new JQuickHttpRequest();
        request.setMethod(exchange.getRequestMethod());
        request.setUri(exchange.getRequestURI().toString());
        request.setPath(exchange.getRequestURI().getPath());
        request.setHeaders(headers(exchange.getRequestHeaders()));
        request.setQuery(query(exchange.getRequestURI().getRawQuery()));
        request.setBody(readBody(exchange, config.getMaxRequestSize()));
        String sessionId = request.cookie(config.getSessionCookieName());
        request.setSessionId(sessionId);
        JQuickBISession session = router.getSessionManager().get(sessionId);
        request.getAttributes().put("session", session);
        JQuickBIContext biContext = JQuickBIContext.builder()
                .tenantId(header(request, "x-quick-bi-tenant"))
                .userId(header(request, "x-quick-bi-user"))
                .userName(header(request, "x-quick-bi-user-name"))
                .locale(request.header("accept-language"))
                .traceId(request.header("x-quick-bi-trace"))
                .timeoutMillis(parseTimeout(request.header("x-quick-bi-timeout"), config.getConnectTimeoutMillis()))
                .principal(session == null ? null : session.getPrincipal())
                .build();
        request.setBiContext(biContext);
        JQuickRequestContext requestContext = new JQuickRequestContext();
        requestContext.setPath(request.getPath());
        requestContext.setMethod(request.getMethod());
        requestContext.setClientIp(remoteAddress(exchange));
        requestContext.setSessionId(sessionId);
        requestContext.setCsrfToken(request.header("x-quick-bi-csrf"));
        requestContext.setBiContext(biContext);
        request.setRequestContext(requestContext);
        return request;
    }

    private void write(HttpExchange exchange, JQuickHttpResponse response, JQuickServerConfig config) throws IOException {
        byte[] body = response.getBody();
        Headers headers = exchange.getResponseHeaders();
        for (Map.Entry<String, String> entry : response.getHeaders().entrySet()) {
            headers.set(entry.getKey(), entry.getValue());
        }
        boolean gzip = config.isGzipEnabled() && requestAcceptsGzip(exchange.getRequestHeaders()) && body.length > 0;
        if (gzip) {
            ByteArrayOutputStream compressed = new ByteArrayOutputStream();
            try (GZIPOutputStream out = new GZIPOutputStream(compressed)) {
                out.write(body);
            }
            body = compressed.toByteArray();
            headers.set("Content-Encoding", "gzip");
        }
        if (body.length == 0) {
            exchange.sendResponseHeaders(response.getStatus(), -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(response.getStatus(), body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
