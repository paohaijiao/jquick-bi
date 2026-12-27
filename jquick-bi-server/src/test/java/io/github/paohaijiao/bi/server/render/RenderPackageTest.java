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

package io.github.paohaijiao.bi.server.render;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.service.JQuickCanvasService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/server/render 包的业务语义测试。
 */
class RenderPackageTest {

    /**
     * 校验脱敏器脱敏手机号并遵守开关关闭配置。
     */
    @Test
    void maskerRedactsMobileAndHonorsDisabledFlag() {
        JQuickBISensitiveMasker enabled = new JQuickBISensitiveMasker(true);
        assertEquals("联系 138****5678", enabled.mask("联系 13812345678"));
        assertNull(enabled.mask(null));
        assertEquals("", enabled.mask(""));

        JQuickBISensitiveMasker disabled = new JQuickBISensitiveMasker(false);
        assertEquals("联系 13812345678", disabled.mask("联系 13812345678"));
    }

    /**
     * 校验脱敏器脱敏身份证号并保留校验位。
     */
    @Test
    void maskerRedactsIdCardAndPreservesCheckDigit() {
        JQuickBISensitiveMasker masker = new JQuickBISensitiveMasker(true);
        assertEquals("1101**********123X", masker.mask("11010119900307123X"));
        assertEquals("1101**********123x", masker.mask("11010119900307123x"));
    }

    /**
     * 校验脱敏器仅在精确的数字边界匹配。
     */
    @Test
    void maskerOnlyMatchesExactDigitBoundaries() {
        JQuickBISensitiveMasker masker = new JQuickBISensitiveMasker(true);
        // 12 位数字既不是手机号也不是身份证号，保持原样
        assertEquals("123456789012", masker.mask("123456789012"));
        // 手机号前后紧邻数字时不匹配
        assertEquals("0138123456789", masker.mask("0138123456789"));
    }

    /**
     * 校验页面装配器拒绝 null 依赖与空白源码入口。
     */
    @Test
    void pageAssemblerRejectsNullDependenciesAndBlankSourceUrl() {
        JQuickCanvasService service = new JQuickCanvasService();
        JQuickBISensitiveMasker masker = new JQuickBISensitiveMasker(true);
        JQuickBIMetrics metrics = new JQuickBIMetrics();

        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIPageAssembler(null, masker, "/src", metrics)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIPageAssembler(service, null, "/src", metrics)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIPageAssembler(service, masker, "/src", null)).getErrorCode());
        assertEquals(JQuickErrorCode.CONFIG_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIPageAssembler(service, masker, "  ", metrics)).getErrorCode());
    }
}
