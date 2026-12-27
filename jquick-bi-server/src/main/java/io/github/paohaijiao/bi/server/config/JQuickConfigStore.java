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
package io.github.paohaijiao.bi.server.config;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickGlobalConfig;

/**
 * 全局配置持有者。重载时先校验新配置，失败则保留当前配置。
 */
public class JQuickConfigStore {

    private volatile JQuickGlobalConfig current;

    private volatile String sourcePath;

    public JQuickConfigStore(JQuickGlobalConfig initial, String sourcePath) {
        if (initial == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "初始配置不能为 null");
        }
        this.current = JQuickConfigLoader.validate(initial);
        this.sourcePath = sourcePath;
    }

    public JQuickGlobalConfig current() {
        return current;
    }

    public String sourcePath() {
        return sourcePath;
    }

    /**
     * 重新加载配置。新配置校验失败时保持原配置不变。
     */
    public JQuickGlobalConfig reload(String path) {
        JQuickGlobalConfig candidate = JQuickConfigLoader.load(path);
        this.current = candidate;
        this.sourcePath = path;
        return candidate;
    }
}
