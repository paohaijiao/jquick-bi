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

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;

import java.util.Map;

/**
 * 画布元素构造 SPI。编辑态只提交元素描述，由画布领域实现构造具体元素。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickCanvasElementFactory {

    /**
     * 返回实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 按描述构造元素。
     *
     * @param spec 元素描述，不可为 null
     * @return 画布元素
     * @throws JQuickBIException 描述非法或构造失败
     */
    JQuickCanvasElement create(Map<String, Object> spec);
}
