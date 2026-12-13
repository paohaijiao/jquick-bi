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
package io.github.paohaijiao.bi.core.render;

/**
 * HTML 语法树节点。
 *
 * <p>线程安全：{@link #render(StringBuilder)} 必须无副作用，同一节点可并发输出。</p>
 */
public interface JQuickHtmlNode {

    /**
     * 返回节点名称。
     *
     * @return 节点名称
     */
    String getNodeName();

    /**
     * 把节点内容写入给定缓冲区，不修改节点状态。
     *
     * @param out 输出缓冲区，不可为 null
     * @throws IllegalArgumentException out 为 null
     */
    void render(StringBuilder out);

    /**
     * 返回节点序列化结果。
     *
     * @return HTML 片段
     */
    String toString();
}
