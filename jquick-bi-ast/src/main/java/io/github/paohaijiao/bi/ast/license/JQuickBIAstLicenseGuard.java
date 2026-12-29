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
package io.github.paohaijiao.bi.ast.license;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickLicenseHook;
import io.github.paohaijiao.bi.core.license.JQuickLicenseSupport;
import io.github.paohaijiao.bi.core.render.JQuickAttributeDefinition;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;

import java.util.List;

/**
 * 授权钩子统一入口。判定一律交给 core 的授权 SPI，钩子异常按拒绝处理。
 */
public final class JQuickBIAstLicenseGuard {

    private JQuickBIAstLicenseGuard() {
    }

    /**
     * 判断能力是否放行。授权标识为空表示免费能力
     */
    public static boolean isAllowed(JQuickFeatureKey featureKey, JQuickBIContext context) {
        if (featureKey == null || featureKey.isFree()) {
            return true;
        }
        try {
            return JQuickLicenseSupport.isAllowed(featureKey, context);
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /**
     * 执行创建元素前的判定
     */
    public static boolean beforeCreate(JQuickElementDefinition definition, JQuickBIContext context) {
        if (definition == null) {
            return false;
        }
        for (JQuickLicenseHook hook : hooks()) {
            if (!invoke(hook.beforeCreate(definition, context))) {
                return false;
            }
        }
        return isAllowed(definition.getFeatureKey(), context);
    }

    /**
     * 执行设置属性前的判定
     */
    public static boolean beforeSetAttribute(JQuickAttributeDefinition definition, JQuickBIContext context) {
        if (definition == null) {
            return false;
        }
        for (JQuickLicenseHook hook : hooks()) {
            if (!invoke(hook.beforeSetAttribute(definition, context))) {
                return false;
            }
        }
        return isAllowed(definition.getFeatureKey(), context);
    }

    /**
     * 按授权标识执行属性判定，不触发属性钩子回调
     */
    public static boolean attributeAllowed(JQuickFeatureKey featureKey, JQuickBIContext context) {
        return isAllowed(featureKey, context);
    }

    /**
     * 执行序列化前的最终判定
     */
    public static boolean beforeRender(JQuickHtmlNode node, JQuickBIContext context) {
        if (node == null) {
            return false;
        }
        for (JQuickLicenseHook hook : hooks()) {
            if (!invoke(hook.beforeRender(node, context))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 通知全部钩子发生了拦截。审计失败不影响主流程
     */
    public static void onBlocked(JQuickFeatureKey featureKey, JQuickBIContext context, String strategy) {
        for (JQuickLicenseHook hook : hooks()) {
            try {
                hook.onBlocked(featureKey, context, strategy);
            } catch (RuntimeException ignored) {
                // 审计回调失败不改变隔离结果。
            }
        }
    }

    private static boolean invoke(Boolean allowed) {
        return allowed != null && allowed.booleanValue();
    }

    private static List<JQuickLicenseHook> hooks() {
        return JQuickSpiRegistry.all(JQuickLicenseHook.class);
    }
}
