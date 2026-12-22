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
package io.github.paohaijiao.bi.core.license;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;

/**
 * 授权钩子。
 *
 * <p>线程安全：实现不得修改上下文之外的全局状态。</p>
 */
public interface JQuickLicenseHook {

    /**
     * 返回钩子标识。
     *
     * @return 钩子标识
     */
    default String getId() {
        return getClass().getName();
    }

    /**
     * 创建元素前的回调点。
     *
     * @param definition 元素定义
     * @param context    BI 上下文
     * @return 放行返回 true
     */
    default boolean beforeCreate(JQuickElementDefinition definition, JQuickBIContext context) {
        return true;
    }

    /**
     * 设置属性前的回调点。
     *
     * @param definition 属性定义
     * @param context    BI 上下文
     * @return 放行返回 true
     */
    default boolean beforeSetAttribute(JQuickAttributeDefinition definition, JQuickBIContext context) {
        return true;
    }

    /**
     * 序列化输出前的回调点，用于拦截绕过。
     *
     * @param node    AST 节点
     * @param context BI 上下文
     * @return 放行返回 true
     */
    default boolean beforeRender(JQuickHtmlNode node, JQuickBIContext context) {
        return true;
    }

    /**
     * 拦截发生时记录审计信息。实现不得输出授权凭证。
     *
     * @param featureKey 被拦截的授权标识
     * @param context    BI 上下文
     * @param strategy   隔离策略标识
     */
    default void onBlocked(JQuickFeatureKey featureKey, JQuickBIContext context, String strategy) {
    }
}
