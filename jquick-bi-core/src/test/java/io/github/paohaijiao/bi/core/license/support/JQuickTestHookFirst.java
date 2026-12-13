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
package io.github.paohaijiao.bi.core.license.support;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import io.github.paohaijiao.bi.core.license.JQuickLicenseHook;

/**
 * 高优先级授权钩子，仅记录授权标识与隔离策略。
 */
@Priority(100)
public class JQuickTestHookFirst implements JQuickLicenseHook {

    @Override
    public void onBlocked(JQuickFeatureKey featureKey, JQuickBIContext context, String strategy) {
        JQuickHookRecords.add("first:" + featureKey.getKey() + ":" + strategy);
    }
}
