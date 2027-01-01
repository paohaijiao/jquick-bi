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

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.document.JQuickBICanvasDocument;
import io.github.paohaijiao.bi.server.dto.JQuickApiResponse;
import io.github.paohaijiao.bi.server.http.JQuickHttpHandler;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.render.JQuickBIPageAssembler;
import io.github.paohaijiao.bi.server.service.JQuickCanvasService;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 画布页面与草稿保存端点。
 */
public class JQuickCanvasHandler implements JQuickHttpHandler {

    private final JQuickCanvasService canvasService;

    private final JQuickBIPageAssembler pageAssembler;

    public JQuickCanvasHandler(JQuickCanvasService canvasService, JQuickBIPageAssembler pageAssembler) {
        if (canvasService == null || pageAssembler == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布服务与装配器不能为 null");
        }
        this.canvasService = canvasService;
        this.pageAssembler = pageAssembler;
    }

    private static String canvasId(String path) {
        if (path == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布标识不能为空");
        }
        String value = path.startsWith("/") ? path.substring(1) : path;
        int slash = value.indexOf('/');
        if (slash > 0) {
            value = value.substring(0, slash);
        }
        if (value.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布标识不能为空");
        }
        return value;
    }

    private static String trace(JQuickHttpRequest request) {
        return request.getBiContext() == null ? null : request.getBiContext().getTraceId();
    }

    @Override
    public JQuickHttpResponse handle(JQuickHttpRequest request) {
        String path = request.getPath();
        if (path != null && path.endsWith("/save") && "POST".equalsIgnoreCase(request.getMethod())) {
            return save(request);
        }
        String canvasId = canvasId(path);
        JQuickBIContext context = request.getBiContext();
        long version = canvasService.load(canvasId).getVersion();
        String requested = request.param("version");
        if (requested != null && !requested.trim().isEmpty()) {
            version = Long.parseLong(requested);
        }
        return pageAssembler.assemble(canvasId, version, context);
    }

    private JQuickHttpResponse save(JQuickHttpRequest request) {
        String path = request.getPath();
        String canvasId = canvasId(path.substring(0, path.length() - "/save".length()));
        String versionParam = request.param("version");
        if (versionParam == null || versionParam.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "保存请求缺少版本号");
        }
        String json = new String(request.getBody(), StandardCharsets.UTF_8);
        JQuickBICanvasDocument document = JQuickJsonUtils.fromJson(json, JQuickBICanvasDocument.class);
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "画布文档不能为空");
        }
        JQuickBICanvas canvas = JQuickBICanvas.fromDocument(document);
        if (!canvasId.equals(canvas.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "画布标识与文档不一致");
        }
        canvasService.save(canvas, Long.parseLong(versionParam));
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("canvasId", canvas.getId());
        data.put("version", canvas.getVersion());
        return JQuickHttpResponse.json(200, JQuickApiResponse.ok(data, trace(request)));
    }
}
