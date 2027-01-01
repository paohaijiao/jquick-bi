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
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;
import io.github.paohaijiao.bi.server.ops.JQuickBIAuditService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 请求审计拦截器。只记录路径、方法与状态码，不记录请求体与凭据。
 */
public class JQuickAuditInterceptor implements JQuickHttpInterceptor {

    private final JQuickBIAuditService auditService;

    public JQuickAuditInterceptor(JQuickBIAuditService auditService) {
        if (auditService == null) {
            throw new IllegalArgumentException("审计服务不能为 null");
        }
        this.auditService = auditService;
    }

    @Override
    public JQuickHttpResponse before(JQuickHttpRequest request) {
        return null;
    }

    @Override
    public void after(JQuickHttpRequest request, JQuickHttpResponse response) {
        if (request == null || response == null) {
            return;
        }
        JQuickBISession session = (JQuickBISession) request.getAttributes().get("session");
        Map<String, Object> detail = new LinkedHashMap<String, Object>();
        detail.put("method", request.getMethod());
        detail.put("status", response.getStatus());
        auditService.record("http.request", request.getPath(), response.getStatus() < 400 ? "success" : "failure", request.getBiContext(), detail);
    }
}
