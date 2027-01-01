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

import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.server.http.JQuickHttpInterceptor;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 写请求的 CSRF 令牌校验。
 */
public class JQuickCsrfInterceptor implements JQuickHttpInterceptor {

    private static final String HEADER = "x-quick-bi-csrf";

    private final Set<String> skipPaths = new HashSet<String>();

    public JQuickCsrfInterceptor(String... skipPaths) {
        if (skipPaths != null) {
            this.skipPaths.addAll(Arrays.asList(skipPaths));
        }
    }

    @Override
    public JQuickHttpResponse before(JQuickHttpRequest request) {
        String method = request.getMethod() == null ? "GET" : request.getMethod().toUpperCase();
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)
                || skipPaths.contains(request.getPath())) {
            return null;
        }
        JQuickBISession session = (JQuickBISession) request.getAttributes().get("session");
        String token = request.header(HEADER);
        if (session == null || token == null || !token.equals(session.getCsrfToken())) {
            return JQuickHttpResponse.error(403,
                    JQuickErrorCode.PERMISSION_DENIED.getCode(), "CSRF 校验失败");
        }
        return null;
    }

    @Override
    public void after(JQuickHttpRequest request, JQuickHttpResponse response) {
        // 无需后置处理
    }
}
