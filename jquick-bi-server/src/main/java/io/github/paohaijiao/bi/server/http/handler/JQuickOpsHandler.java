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
import io.github.paohaijiao.bi.core.ops.JQuickShareToken;
import io.github.paohaijiao.bi.server.http.JQuickHttpHandler;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;
import io.github.paohaijiao.bi.server.ops.JQuickBIAuditService;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.ops.JQuickBIScheduler;
import io.github.paohaijiao.bi.server.ops.JQuickBIShareTokenService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康、指标、审计、调度与分享令牌端点。
 */
public class JQuickOpsHandler implements JQuickHttpHandler {

    private final JQuickBIMetrics metrics;

    private final JQuickBIAuditService auditService;

    private final JQuickBIScheduler scheduler;

    private final JQuickBIShareTokenService shareTokenService;

    public JQuickOpsHandler(JQuickBIMetrics metrics, JQuickBIAuditService auditService, JQuickBIScheduler scheduler, JQuickBIShareTokenService shareTokenService) {
        if (metrics == null || auditService == null || scheduler == null || shareTokenService == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "运维端点依赖不能为 null");
        }
        this.metrics = metrics;
        this.auditService = auditService;
        this.scheduler = scheduler;
        this.shareTokenService = shareTokenService;
    }

    private static void requirePost(JQuickHttpRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "该端点只支持 POST");
        }
    }

    private static Map<String, Object> queryCriteria(JQuickHttpRequest request) {
        Map<String, Object> criteria = new LinkedHashMap<String, Object>();
        for (String key : new String[]{"principal", "action", "object", "traceId"}) {
            String value = request.param(key);
            if (value != null && !value.trim().isEmpty()) {
                criteria.put(key, value);
            }
        }
        return criteria;
    }

    private static String principal(JQuickHttpRequest request) {
        JQuickBISession session = (JQuickBISession) request.getAttributes().get("session");
        return session == null || session.getPrincipal() == null
                ? null : session.getPrincipal().getId();
    }

    private static long parseLong(String value, long fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException failure) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "数值参数非法: " + value);
        }
    }

    @Override
    public JQuickHttpResponse handle(JQuickHttpRequest request) {
        String path = request.getPath();
        if ("/health".equals(path)) {
            Map<String, Object> status = new LinkedHashMap<String, Object>();
            status.put("status", "UP");
            return JQuickHttpResponse.json(200, status);
        }
        if ("/metrics".equals(path)) {
            return JQuickHttpResponse.json(200, metrics.snapshot());
        }
        if ("/audit".equals(path)) {
            return JQuickHttpResponse.json(200, auditService.query(queryCriteria(request)));
        }
        if ("/scheduler/trigger".equals(path)) {
            requirePost(request);
            scheduler.trigger(request.param("taskId"));
            return JQuickHttpResponse.text(200, "OK");
        }
        if ("/share/issue".equals(path)) {
            requirePost(request);
            long ttl = parseLong(request.param("ttl"), 3600L);
            JQuickShareToken token = shareTokenService.issue(
                    request.param("canvasId"), principal(request), ttl);
            Map<String, Object> data = new LinkedHashMap<String, Object>();
            data.put("token", token.getToken());
            data.put("expiresAt", token.getExpiresAt());
            return JQuickHttpResponse.json(200, data);
        }
        if ("/share/verify".equals(path)) {
            return JQuickHttpResponse.text(200, shareTokenService.verify(request.param("token")));
        }
        if ("/share/revoke".equals(path)) {
            requirePost(request);
            shareTokenService.revoke(request.param("token"));
            return JQuickHttpResponse.text(200, "OK");
        }
        return JQuickHttpResponse.error(404, "BI-HTTP-404", "运维端点不存在");
    }
}
