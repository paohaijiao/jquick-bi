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
import io.github.paohaijiao.bi.core.license.JQuickLicense;

/**
 * 测试授权实现。通过上下文变量控制是否放行。
 */
public class JQuickBIAstTestLicense implements JQuickLicense {

    @Override
    public String getId() {
        return "jquick-bi-ast-test-license";
    }

    @Override
    public boolean isAllowed(JQuickFeatureKey featureKey, JQuickBIContext context) {
        if (featureKey == null) {
            return false;
        }
        if (featureKey.isFree()) {
            return true;
        }
        return context != null && Boolean.TRUE.equals(context.getVariable("license.allowed"));
    }
}
