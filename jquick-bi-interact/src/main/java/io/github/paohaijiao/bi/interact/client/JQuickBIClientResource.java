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
package io.github.paohaijiao.bi.interact.client;
import lombok.Data;

/**
 * 客户端静态资源描述。供服务端按清单发布脚本。
 *
 * <p>线程安全：实例构造完成后不再修改。</p>
 */
@Data
public final class JQuickBIClientResource {

    private final String path;

    private final String contentType;

    private final String content;

    private final String fallback;

    /**
     * 构造资源描述
     */
    public JQuickBIClientResource(String path, String contentType, String content, String fallback) {
        if (path == null || path.trim().isEmpty() || content == null) {
            throw new IllegalArgumentException("资源路径与内容不能为 null");
        }
        this.path = path;
        this.contentType = contentType;
        this.content = content;
        this.fallback = fallback;
    }

}
