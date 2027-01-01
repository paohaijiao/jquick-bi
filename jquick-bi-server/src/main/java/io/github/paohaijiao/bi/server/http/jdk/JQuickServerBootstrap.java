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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.handler.JQuickCanvasHandler;
import io.github.paohaijiao.bi.server.http.handler.JQuickOpsHandler;
import io.github.paohaijiao.bi.server.http.handler.JQuickStaticResourceHandler;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickAuditInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickAuthInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickCorsInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickCsrfInterceptor;
import io.github.paohaijiao.bi.server.http.routing.JQuickRouter;
import io.github.paohaijiao.bi.server.http.session.JQuickSessionManager;
import io.github.paohaijiao.bi.server.ops.JQuickBIAuditService;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.ops.JQuickBIScheduler;
import io.github.paohaijiao.bi.server.ops.JQuickBIShareTokenService;
import io.github.paohaijiao.bi.server.render.JQuickBIPageAssembler;
import io.github.paohaijiao.bi.server.service.JQuickCanvasService;

/**
 * 默认路由与拦截器装配。调用方可在返回路由上继续注册自定义端点。
 */
public final class JQuickServerBootstrap {

    private JQuickServerBootstrap() {
    }

    /**
     * 构造默认路由。
     */
    public static JQuickRouter router(JQuickServerConfig config, JQuickBIAuditService auditService, JQuickBIMetrics metrics, JQuickBIScheduler scheduler, JQuickBIShareTokenService shareTokens, JQuickCanvasService canvasService, JQuickBIPageAssembler pageAssembler) {
        if (config == null || auditService == null || metrics == null || scheduler == null || shareTokens == null || canvasService == null || pageAssembler == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "服务装配依赖不能为空");
        }
        JQuickSessionManager sessions = new JQuickSessionManager(config.getSessionTimeoutSeconds());
        JQuickRouter router = new JQuickRouter(config, sessions);
        router.addInterceptor(new JQuickCorsInterceptor());
        router.addInterceptor(new JQuickCsrfInterceptor("/share/issue", "/share/revoke", "/scheduler/trigger"));
        router.addInterceptor(new JQuickAuthInterceptor(config.getStaticMapping()));
        router.addInterceptor(new JQuickAuditInterceptor(auditService));
        JQuickOpsHandler ops = new JQuickOpsHandler(metrics, auditService, scheduler, shareTokens);
        router.register("GET", "/health", ops);
        router.register("GET", "/metrics", ops);
        router.register("GET", "/audit", ops);
        router.register("POST", "/scheduler/trigger", ops);
        router.register("POST", "/share/issue", ops);
        router.register("GET", "/share/verify", ops);
        router.register("POST", "/share/revoke", ops);
        JQuickCanvasHandler canvas = new JQuickCanvasHandler(canvasService, pageAssembler);
        router.register("GET", "/canvas/*", canvas);
        router.register("POST", "/canvas/*", canvas);
        router.register("GET", config.getStaticMapping() + "/*", new JQuickStaticResourceHandler(config));
        return router;
    }
}
