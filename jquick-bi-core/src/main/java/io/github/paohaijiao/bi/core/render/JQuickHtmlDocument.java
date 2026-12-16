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
 * 完整 HTML 页面节点。由 AST 层实现，服务端只负责装配子树与源码入口。
 *
 * <p>线程安全：一次页面装配使用一个实例，不要求跨请求复用。</p>
 */
public interface JQuickHtmlDocument extends JQuickHtmlNode {

    /**
     * 设置页面标题。
     *
     * @param title 页面标题
     */
    void setTitle(String title);

    /**
     * 添加页面主体子节点。
     *
     * @param node 子树根节点
     */
    void addBodyNode(JQuickHtmlNode node);

    /**
     * 添加源码获取入口。该入口不受元素授权隔离影响。
     *
     * @param url 源码入口地址
     */
    void addSourceEntry(String url);
}
