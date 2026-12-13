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
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 功能授权 SPI。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickLicense {

    /**
     * 返回授权实现标识。
     *
     * @return 实现标识
     */
    default String getId() {
        return getClass().getName();
    }

    /**
     * 判断当前上下文是否可使用指定能力。
     *
     * @param featureKey 授权标识，不可为 null
     * @param context    BI 上下文
     * @return 放行返回 true
     */
    boolean isAllowed(JQuickFeatureKey featureKey, JQuickBIContext context);

    /**
     * 校验指定能力，未授权时抛出受控异常。
     *
     * @param featureKey 授权标识
     * @param context    BI 上下文
     * @throws JQuickBIException 能力未授权
     */
    default void check(JQuickFeatureKey featureKey, JQuickBIContext context) {
        if (!isAllowed(featureKey, context)) {
            String key = featureKey == null ? "null" : featureKey.getKey();
            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "功能未授权: " + key);
        }
    }
}
