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
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;

import java.util.List;

/**
 * 授权判定入口。未注册授权实现时按最保守策略处理：免费能力放行，其余一律拒绝；
 * 存在多个实现时要求全部放行，任一实现异常或拒绝均按未授权处理。
 *
 * <p>线程安全：无状态静态门面，判定过程不修改上下文。</p>
 */
public final class JQuickLicenseSupport {

    private JQuickLicenseSupport() {
    }

    /**
     * 判断能力是否放行。
     *
     * @param featureKey 授权标识，null 按未授权处理
     * @param context    BI 上下文
     * @return 放行返回 true
     */
    public static boolean isAllowed(JQuickFeatureKey featureKey, JQuickBIContext context) {
        if (featureKey == null) {
            return false;
        }
        List<JQuickLicense> licenses = JQuickSpiRegistry.all(JQuickLicense.class);
        if (licenses.isEmpty()) {
            return featureKey.isFree();
        }
        for (JQuickLicense license : licenses) {
            try {
                if (!license.isAllowed(featureKey, context)) {
                    return false;
                }
            } catch (RuntimeException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * 按功能层级判断能力是否放行。用于仅声明层级而未生成授权标识的场景。
     *
     * @param tier    功能层级，null 按未授权处理
     * @param context BI 上下文
     * @return 放行返回 true
     */
    public static boolean isAllowed(JQuickFeatureTier tier, JQuickBIContext context) {
        if (tier == null) {
            return false;
        }
        return isAllowed(JQuickFeatureKey.of("tier." + tier.name(), tier), context);
    }

    /**
     * 校验能力，未授权时抛出业务异常。
     *
     * @param featureKey 授权标识
     * @param context    BI 上下文
     * @throws JQuickBIException 能力未授权
     */
    public static void check(JQuickFeatureKey featureKey, JQuickBIContext context) {
        if (!isAllowed(featureKey, context)) {
            String key = featureKey == null ? "null" : featureKey.getKey();
            throw JQuickBIException.of(JQuickErrorCode.LICENSE_DENIED, "功能未授权: " + key);
        }
    }
}
