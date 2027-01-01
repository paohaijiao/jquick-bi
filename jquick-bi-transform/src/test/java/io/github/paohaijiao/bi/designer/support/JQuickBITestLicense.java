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
package io.github.paohaijiao.bi.designer.support;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickLicense;

/**
 * 测试用授权实现。免费能力与图表物料放行，付费元素拒绝。
 */
@Priority(100)
public final class JQuickBITestLicense implements JQuickLicense {

    @Override
    public String getId() {
        return "jquick-designer-test-license";
    }

    @Override
    public boolean isAllowed(JQuickFeatureKey featureKey, JQuickBIContext context) {
        if (featureKey == null) {
            return false;
        }
        return featureKey.isFree() || featureKey.getKey().startsWith("chart.");
    }
}
