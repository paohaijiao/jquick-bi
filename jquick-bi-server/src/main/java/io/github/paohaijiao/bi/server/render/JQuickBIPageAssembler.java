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
package io.github.paohaijiao.bi.server.render;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.render.JQuickHtmlDocument;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.element.JQuickComponentTranslator;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlDocumentFactory;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.service.JQuickCanvasService;

import java.util.Collections;
import java.util.Map;

/**
 * 整页装配器。经 SPI 获取元素节点，装配为完整页面并输出 HTML。
 */
public class JQuickBIPageAssembler {

    private final JQuickCanvasService canvasService;

    private final JQuickBISensitiveMasker masker;

    private final String sourceCodeUrl;

    private final JQuickBIMetrics metrics;

    public JQuickBIPageAssembler(JQuickCanvasService canvasService, JQuickBISensitiveMasker masker, String sourceCodeUrl, JQuickBIMetrics metrics) {
        if (canvasService == null || masker == null || metrics == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "装配器依赖不能为 null");
        }
        if (sourceCodeUrl == null || sourceCodeUrl.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "源码获取入口地址不能为空");
        }
        this.canvasService = canvasService;
        this.masker = masker;
        this.sourceCodeUrl = sourceCodeUrl;
        this.metrics = metrics;
    }

    public JQuickHttpResponse assemble(String canvasId, long expectedVersion, JQuickBIContext context) {
        return assemble(canvasId, expectedVersion, context, Collections.<String, JQuickBIDataSet>emptyMap());
    }

    /**
     * 装配指定版本的已发布画布。
     */
    public JQuickHttpResponse assemble(String canvasId, long expectedVersion, JQuickBIContext context, Map<String, JQuickBIDataSet> dataSets) {
        long started = System.nanoTime();
        JQuickBICanvas canvas = canvasService.requirePublished(canvasId);
        canvas.checkVersion(expectedVersion);
        JQuickHtmlDocumentFactory factory = JQuickSpiRegistry.highest(JQuickHtmlDocumentFactory.class).orElse(null);
        if (factory == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "未注册 HTML 文档实现，无法装配页面");
        }
        JQuickHtmlDocument page = factory.create();
        if (page == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "HTML 文档实现返回空实例");
        }
        page.setTitle(canvas.getName());
        Map<String, JQuickBIDataSet> safeDataSets = dataSets == null ? Collections.<String, JQuickBIDataSet>emptyMap() : dataSets;
        for (JQuickCanvasElement element : canvas.getElements()) {
            JQuickComponentTranslator translator = JQuickSpiRegistry.highest(JQuickComponentTranslator.class, candidate -> candidate != null && candidate.supports(element)).orElse(null);
            if (translator == null) {
                continue;
            }
            JQuickHtmlNode node = translator.translate(
                    element, safeDataSets.get(element.getId()), context);
            if (node != null) {
                page.addBodyNode(node);
            }
        }
        page.addSourceEntry(sourceCodeUrl);
        String html = masker.mask(page.toString());
        metrics.recordRender(System.nanoTime() - started);
        return JQuickHttpResponse.html(200, html);
    }
}
