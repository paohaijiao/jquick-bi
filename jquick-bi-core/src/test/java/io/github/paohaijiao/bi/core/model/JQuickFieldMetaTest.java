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

package io.github.paohaijiao.bi.core.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JQuickFieldMetaTest {

    @Test
    void fieldMetaComparesByValueAndRejectsMissingIdentity() {
        JQuickFieldMeta first = new JQuickFieldMeta("amount", "销售额", JQuickDataType.DECIMAL, false);
        JQuickFieldMeta second = new JQuickFieldMeta("amount", "销售额", JQuickDataType.DECIMAL, false);
        JQuickFieldMeta other = new JQuickFieldMeta("quantity", "数量", JQuickDataType.INTEGER, true);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, other);
        assertFalse(first.isNullable());
        assertTrue(first.toString().contains("amount"));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
        assertThrows(JQuickBIException.class, () -> new JQuickFieldMeta(" ", "销售额", JQuickDataType.DECIMAL, false)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,assertThrows(JQuickBIException.class,
                        () -> new JQuickFieldMeta("amount", "销售额", null, false))
                        .getErrorCode());
    }

    @Test
    void fieldMetaSettersKeepIdentityAndTypeValid() {
        JQuickFieldMeta field = new JQuickFieldMeta();
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> field.setName("")).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> field.setDataType(null))
                        .getErrorCode());
        field.setName("region");
        field.setLabel("地区");
        field.setDataType(JQuickDataType.STRING);
        field.setNullable(true);
        assertEquals("region", field.getName());
        assertEquals(JQuickDataType.STRING, field.getDataType());
        assertTrue(field.isNullable());
    }
}
