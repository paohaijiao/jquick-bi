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
package io.github.paohaijiao.bi.ast.support;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickLicenseHook;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 测试授权钩子，记录拦截并通过上下文变量模拟序列化前拒绝。
 */
public class JQuickBIAstTestHook implements JQuickLicenseHook {

    private static final List<String> BLOCKED = new CopyOnWriteArrayList<String>();

    /**
     * 返回拦截记录。
     *
     * @return 拦截记录清单
     */
    public static List<String> blocked() {
        return BLOCKED;
    }

    /**
     * 清空拦截记录。
     */
    public static void reset() {
        BLOCKED.clear();
    }

    @Override
    public String getId() {
        return "jquick-bi-ast-test-hook";
    }

    @Override
    public boolean beforeRender(JQuickHtmlNode node, JQuickBIContext context) {
        return context == null || !Boolean.TRUE.equals(context.getVariable("hook.reject"));
    }

    @Override
    public void onBlocked(JQuickFeatureKey featureKey, JQuickBIContext context, String strategy) {
        BLOCKED.add((featureKey == null ? "unknown" : featureKey.getKey()) + ":" + strategy);
    }
}
