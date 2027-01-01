/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
import io.github.paohaijiao.bi.core.license.JQuickFeatureTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/ast/license 包级业务测试：隔离策略枚举与授权判定。 */
class LicensePackageTest {

    /**
     * 校验属性与元素隔离策略枚举暴露回退与严格策略。
     */
    @Test
    void isolationEnumsExposeFallbackAndStrictStrategies() {
        assertArrayEquals(new JQuickBIAstAttributeIsolation[]{
                JQuickBIAstAttributeIsolation.DROP,
                JQuickBIAstAttributeIsolation.DEFAULT,
                JQuickBIAstAttributeIsolation.PLACEHOLDER,
                JQuickBIAstAttributeIsolation.THROW
        }, JQuickBIAstAttributeIsolation.values());
        assertArrayEquals(new JQuickBIAstElementIsolation[]{
                JQuickBIAstElementIsolation.SKIP,
                JQuickBIAstElementIsolation.FALLBACK,
                JQuickBIAstElementIsolation.PLACEHOLDER,
                JQuickBIAstElementIsolation.THROW
        }, JQuickBIAstElementIsolation.values());
    }

    /**
     * 校验授权守卫放行免费能力并拒绝 null 目标。
     */
    @Test
    void guardAllowsFreeCapabilitiesAndRejectsNullTargets() {
        JQuickBIContext context = JQuickBIContext.builder().build();
        assertTrue(JQuickBIAstLicenseGuard.isAllowed(null, context));
        assertTrue(JQuickBIAstLicenseGuard.isAllowed(
                JQuickFeatureKey.of("chart.free", JQuickFeatureTier.FREE), context));
        assertFalse(JQuickBIAstLicenseGuard.beforeCreate(null, context));
        assertFalse(JQuickBIAstLicenseGuard.beforeSetAttribute(null, context));
        assertFalse(JQuickBIAstLicenseGuard.beforeRender(null, context));
    }
}
