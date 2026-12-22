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
package io.github.paohaijiao.bi.core.spi.element;

import io.github.paohaijiao.bi.core.render.JQuickHtmlDocument;

/**
 * HTML 文档工厂。由 AST 层注册实现，服务端通过 SPI 获取页面文档实例。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickHtmlDocumentFactory {

    /**
     * 返回实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 创建新的空文档实例。
     *
     * @return 文档实例
     */
    JQuickHtmlDocument create();
}
