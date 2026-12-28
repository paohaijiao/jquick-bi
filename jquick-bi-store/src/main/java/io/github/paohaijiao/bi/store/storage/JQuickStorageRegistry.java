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
package io.github.paohaijiao.bi.store.storage;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 存储后端查找。按配置类型过滤 SPI 实现，再按优先级选择。
 */
public final class JQuickStorageRegistry {

    public static final String BACKEND_PROPERTY = "jquick.bi.storage.backend";

    public static final String DEFAULT_BACKEND = JQuickJsonStorage.BACKEND_TYPE;

    private JQuickStorageRegistry() {
    }

    /**
     * 按后端类型选择实现
     */
    public static JQuickStorage resolve(String backendType) {
        if (backendType == null || backendType.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "存储后端类型不能为空");
        }
        final String expected = backendType.trim().toLowerCase(java.util.Locale.ROOT);
        List<JQuickStorage> candidates = JQuickSpiRegistry.filtered(JQuickStorage.class, storage -> expected.equals(storage.getBackendType() == null ? "" : storage.getBackendType().toLowerCase(java.util.Locale.ROOT)));
        if (candidates.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "未找到存储后端实现: " + backendType);
        }
        List<JQuickStorage> sorted = new ArrayList<JQuickStorage>(candidates);
        sorted.sort(Comparator.comparingInt(JQuickStorageRegistry::priority));
        return sorted.get(0);
    }

    /**
     * 使用系统配置选择实现。
     *
     * @return 存储实现
     */
    public static JQuickStorage resolve() {
        String configured = System.getProperty(BACKEND_PROPERTY);
        return resolve(configured == null || configured.trim().isEmpty() ? DEFAULT_BACKEND : configured);
    }

    /**
     * 返回全部已注册后端。
     *
     * @return 存储实现清单
     */
    public static List<JQuickStorage> all() {
        return JQuickSpiRegistry.byPriority(JQuickStorage.class);
    }

    private static int priority(JQuickStorage storage) {
        Priority annotation = storage.getClass().getAnnotation(Priority.class);
        return annotation == null ? Integer.MAX_VALUE : annotation.value();
    }
}
