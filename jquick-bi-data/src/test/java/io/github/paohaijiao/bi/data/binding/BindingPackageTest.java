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

package io.github.paohaijiao.bi.data.binding;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class BindingPackageTest {

    /**
     * 校验校验器检查字段、参数与表达式引用。
     */
    @Test
    void validatorChecksFieldParameterAndExpressionReferences() {
        JQuickBIBinding binding = new JQuickBIBinding("sales", "amount");
        binding.setExpression(new JQuickBIExpression("${amount} * 2"));
        assertDoesNotThrow(() -> JQuickBIBindingValidator.validate(binding, Arrays.asList("amount"), null));
        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(binding, Arrays.asList("quantity"), null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(new JQuickBIBinding(null, "amount"), null, null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(new JQuickBIBinding(), null, null)).getErrorCode());
    }

    /**
     * 校验校验器拒绝缺失绑定与未知参数。
     */
    @Test
    void validatorRejectsMissingBindingAndUnknownParameter() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(null, null, null)).getErrorCode());
        JQuickBIBinding binding = new JQuickBIBinding();
        binding.setParameterName("region");
        assertEquals(JQuickErrorCode.PARAM_INVALID, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(binding, null, Collections.singletonList("year"))).getErrorCode());
        assertDoesNotThrow(() -> JQuickBIBindingValidator.validate(binding, null, Collections.singletonList("region")));
    }
}
