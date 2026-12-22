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
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

/**
 * 组件到 HTML 语法树的翻译 SPI。通用元素与图表元素分别注册实现。
 *
 * <p>线程安全：实现需无状态或线程安全；同一元素在同一上下文下多次翻译结果一致。</p>
 */
public interface JQuickComponentTranslator {

    /**
     * 返回翻译器标识。
     *
     * @return 翻译器标识
     */
    String getId();

    /**
     * 判断是否支持该画布元素。
     *
     * @param element 画布元素
     * @return 支持返回 true
     */
    boolean supports(JQuickCanvasElement element);

    /**
     * 把画布元素翻译为 HTML 语法树节点。
     *
     * @param element 画布元素，不可为 null
     * @param dataSet 绑定数据集，无绑定时传 null
     * @param context BI 上下文，不可为 null
     * @return AST 节点
     * @throws JQuickBIException 元素或上下文为空、翻译失败
     */
    JQuickHtmlNode translate(JQuickCanvasElement element, JQuickBIDataSet dataSet, JQuickBIContext context);
}
