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

import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

/**
 * HTML 节点工厂。由 AST 层注册实现，其他模块通过 SPI 构建节点树。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickHtmlNodeFactory {

    /**
     * 返回实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 创建元素节点。
     *
     * @param tagName 标签名，不可为空
     * @return 元素节点
     */
    JQuickHtmlNode createElement(String tagName);

    /**
     * 创建文本节点，输出时由实现负责转义。
     *
     * @param text 文本内容，允许为空
     * @return 文本节点
     */
    JQuickHtmlNode createText(String text);

    /**
     * 创建受信任的原始内容节点。
     *
     * @param html 原始 HTML 片段
     * @return 原始内容节点
     */
    JQuickHtmlNode createRaw(String html);

    /**
     * 把子节点挂到父节点。
     *
     * @param parent 父节点，不可为 null
     * @param child  子节点，不可为 null
     */
    void appendChild(JQuickHtmlNode parent, JQuickHtmlNode child);

    /**
     * 设置节点属性。属性名与值的校验由 AST 实现负责。
     *
     * @param node  目标节点
     * @param name  属性名
     * @param value 属性值
     */
    void setAttribute(JQuickHtmlNode node, String name, Object value);
}
