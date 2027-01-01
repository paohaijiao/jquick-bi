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
package io.github.paohaijiao.bi.designer.draft;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandDocument;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandStack;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditSubmitter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 设计器草稿保存。持久化通过 core 的 JQuickStorage SPI 完成。
 *
 * <p>线程安全：静态入口，不持有可变共享状态。</p>
 */
public final class JQuickBIDraftStore {

    /**
     * 存储命名空间。
     */
    public static final String NAMESPACE = "jquick-bi-designer";

    /**
     * 草稿标记。
     */
    public static final String KIND = "jquick-designer-draft";

    private JQuickBIDraftStore() {
    }

    /**
     * 保存命令栈草稿
     */
    public static void save(String canvasId, String owner, JQuickBIEditCommandStack stack) {
        JQuickStorage storage = storage();
        require(canvasId, owner);
        if (stack == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "命令栈不能为 null");
        }
        Map<String, Object> document = new LinkedHashMap<String, Object>();
        document.put("kind", KIND);
        document.put("canvasId", canvasId);
        document.put("owner", owner);
        document.put("updatedAt", System.currentTimeMillis());
        document.put("payload", JQuickJsonUtils.toJson(stack.toDocument()));
        storage.save(NAMESPACE, key(canvasId, owner), document);
    }

    /**
     * 恢复命令栈草稿
     */
    public static JQuickBIEditCommandStack load(String canvasId, String owner, JQuickBIEditSubmitter submitter) {
        JQuickStorage storage = storage();
        require(canvasId, owner);
        if (submitter == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "提交入口不能为 null");
        }
        Map<String, Object> document = storage.load(NAMESPACE, key(canvasId, owner));
        if (document == null) {
            return null;
        }
        Object kind = document.get("kind");
        Object payload = document.get("payload");
        if (!KIND.equals(kind) || !(payload instanceof CharSequence)) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "设计器草稿格式不受支持");
        }
        JQuickBIEditCommandDocument restored = JQuickJsonUtils.fromJson(payload.toString(), JQuickBIEditCommandDocument.class);
        if (restored == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "设计器草稿内容为空");
        }
        return JQuickBIEditCommandStack.fromDocument(restored, submitter);
    }

    /**
     * 删除草稿
     */
    public static void remove(String canvasId, String owner) {
        JQuickStorage storage = storage();
        require(canvasId, owner);
        storage.delete(NAMESPACE, key(canvasId, owner));
    }

    private static JQuickStorage storage() {
        Optional<JQuickStorage> candidate = JQuickSpiRegistry.highest(JQuickStorage.class);
        if (candidate == null || !candidate.isPresent()) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "未注册持久化实现");
        }
        return candidate.get();
    }

    private static void require(String canvasId, String owner) {
        if (canvasId == null || canvasId.trim().isEmpty()
                || owner == null || owner.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布标识与草稿所有者不能为空");
        }
    }

    private static String key(String canvasId, String owner) {
        return "draft@" + canvasId + "@" + owner;
    }
}
