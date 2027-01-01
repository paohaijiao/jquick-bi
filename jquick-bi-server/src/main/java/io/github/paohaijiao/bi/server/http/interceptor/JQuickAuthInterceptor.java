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
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuthProvider;
import io.github.paohaijiao.bi.server.http.JQuickHttpInterceptor;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 登录与资源权限校验。无鉴权实现时对受保护路径按保守策略拒绝。
 */
public class JQuickAuthInterceptor implements JQuickHttpInterceptor {

    private final Set<String> openPrefixes = new HashSet<String>();

    public JQuickAuthInterceptor(String staticMapping) {
        openPrefixes.addAll(Arrays.asList("/health", "/metrics", "/login"));
        if (staticMapping != null && !staticMapping.trim().isEmpty()) {
            openPrefixes.add(staticMapping);
        }
    }

    private static String action(String method) {
        String verb = method == null ? "GET" : method.toUpperCase(Locale.ROOT);
        return "GET".equals(verb) || "HEAD".equals(verb) ? "view" : "edit";
    }

    @Override
    public JQuickHttpResponse before(JQuickHttpRequest request) {
        String path = request.getPath() == null ? "" : request.getPath();
        if (isOpen(path)) {
            return null;
        }
        JQuickBISession session = (JQuickBISession) request.getAttributes().get("session");
        if (session == null || session.getPrincipal() == null) {
            return JQuickHttpResponse.error(401, JQuickErrorCode.AUTH_FAILED.getCode(), "登录状态无效");
        }
        JQuickAuthProvider provider = JQuickSpiRegistry.highest(JQuickAuthProvider.class).orElse(null);
        if (provider == null || !provider.hasPermission(session.getPrincipal(), path, action(request.getMethod()))) {
            return JQuickHttpResponse.error(403, JQuickErrorCode.PERMISSION_DENIED.getCode(), "没有访问该资源的权限");
        }
        return null;
    }

    @Override
    public void after(JQuickHttpRequest request, JQuickHttpResponse response) {
        // 无需后置处理
    }

    private boolean isOpen(String path) {
        for (String prefix : openPrefixes) {
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                return true;
            }
        }
        return false;
    }
}
