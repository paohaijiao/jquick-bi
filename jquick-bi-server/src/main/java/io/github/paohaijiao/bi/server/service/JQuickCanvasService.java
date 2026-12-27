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
package io.github.paohaijiao.bi.server.service;

import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.document.JQuickBICanvasDocument;

import java.util.Map;

/**
 * 画布服务。经存储 SPI 读写 data 模块的画布文档，不实现存储后端。
 */
public class JQuickCanvasService {

    public static final String NAMESPACE = "canvas";

    private final JQuickStorage storage;

    /**
     * 使用 SPI 查找到的存储实现创建服务。
     */
    public JQuickCanvasService() {
        this(requireStorage());
    }

    /**
     * 使用指定存储后端创建服务。
     *
     * @param storage 存储实现
     */
    public JQuickCanvasService(JQuickStorage storage) {
        if (storage == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "存储实现不能为 null");
        }
        this.storage = storage;
    }

    private static JQuickStorage requireStorage() {
        JQuickStorage storage = JQuickSpiRegistry.highest(JQuickStorage.class).orElse(null);
        if (storage == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "未注册存储实现，无法读取画布");
        }
        return storage;
    }

    /**
     * 加载画布。
     *
     * @param canvasId 画布标识
     * @return 画布领域对象
     */
    public JQuickBICanvas load(String canvasId) {
        if (canvasId == null || canvasId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布标识不能为空");
        }
        Map<String, Object> stored = storage.load(NAMESPACE, canvasId);
        if (stored == null || stored.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "画布不存在: " + canvasId);
        }
        String json = JQuickJsonUtils.toJson(stored);
        JQuickBICanvasDocument document = JQuickJsonUtils.fromJson(json, JQuickBICanvasDocument.class);
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "画布文档解析失败: " + canvasId);
        }
        return JQuickBICanvas.fromDocument(document);
    }

    /**
     * 保存画布，按预期版本检测冲突。
     */
    public void save(JQuickBICanvas canvas, long expectedVersion) {
        if (canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布不能为 null");
        }
        canvas.checkVersion(expectedVersion);
        storage.save(NAMESPACE, canvas.getId(), JQuickJsonUtils.toObject(canvas.toDocument()));
    }

    /**
     * 加载并校验已发布画布。
     */
    public JQuickBICanvas requirePublished(String canvasId) {
        JQuickBICanvas canvas = load(canvasId);
        if (canvas.getPublishStatus() != JQuickPublishStatus.PUBLISHED) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "画布未发布: " + canvasId);
        }
        return canvas;
    }
}
