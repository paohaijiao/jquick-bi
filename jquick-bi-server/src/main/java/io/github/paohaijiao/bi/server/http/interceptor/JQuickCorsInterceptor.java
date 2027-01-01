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
package io.github.paohaijiao.bi.server.http.interceptor;

import io.github.paohaijiao.bi.server.http.JQuickHttpInterceptor;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
/**
 * 跨域响应头与预检请求处理。
 */
public class JQuickCorsInterceptor implements JQuickHttpInterceptor {

    private String allowedOrigin = "*";

    public JQuickCorsInterceptor() {
    }

    public JQuickCorsInterceptor(String allowedOrigin) {
        if (allowedOrigin != null && !allowedOrigin.trim().isEmpty()) {
            this.allowedOrigin = allowedOrigin;
        }
    }

    @Override
    public JQuickHttpResponse before(JQuickHttpRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            JQuickHttpResponse response = new JQuickHttpResponse();
            response.setStatus(204);
            applyHeaders(response);
            return response;
        }
        return null;
    }

    @Override
    public void after(JQuickHttpRequest request, JQuickHttpResponse response) {
        applyHeaders(response);
    }

    private void applyHeaders(JQuickHttpResponse response) {
        response.header("Access-Control-Allow-Origin", allowedOrigin);
        response.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.header("Access-Control-Allow-Headers", "Content-Type, X-Quick-BI-CSRF, X-Quick-BI-Tenant");
    }
}
