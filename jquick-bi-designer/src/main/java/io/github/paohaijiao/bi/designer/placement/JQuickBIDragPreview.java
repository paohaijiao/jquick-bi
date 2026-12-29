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
package io.github.paohaijiao.bi.designer.placement;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 拖拽预览。预览只改本地映射，不修改画布、不提交服务端。
 *
 * <p>线程安全：实例由单次拖拽持有，不保证并发调用安全。</p>
 */
public final class JQuickBIDragPreview {

    private Map<String, Object> serverState = Collections.emptyMap();

    private final Map<String, Object> localChanges = new LinkedHashMap<String, Object>();

    /**
     * 开始预览并记录服务端画布状态
     */
    public void begin(Map<String, Object> snapshot) {
        if (snapshot == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布快照不能为 null");
        }
        serverState = new LinkedHashMap<String, Object>(snapshot);
        localChanges.clear();
    }

    /**
     * 更新本地预览值
     */
    public void change(String elementId, Map<String, Object> spec) {
        if (elementId == null || elementId.trim().isEmpty() || spec == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "预览参数缺失");
        }
        localChanges.put(elementId, new LinkedHashMap<String, Object>(spec));
    }

    /**
     * 返回合并后的当前视图
     */
    public Map<String, Object> currentState() {
        Map<String, Object> result = new LinkedHashMap<String, Object>(serverState);
        result.putAll(localChanges);
        return Collections.unmodifiableMap(result);
    }

    /**
     * 返回服务端快照
     */
    public Map<String, Object> serverState() {
        return Collections.unmodifiableMap(serverState);
    }

    /**
     * 返回是否存在本地预览变更
     */
    public boolean hasChanges() {
        return !localChanges.isEmpty();
    }

    /**
     * 提交成功后清空预览。
     */
    public void clear() {
        localChanges.clear();
    }

    /**
     * 回退到服务端画布状态。
     */
    public void rollback() {
        localChanges.clear();
    }
}
