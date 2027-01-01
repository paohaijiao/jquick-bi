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

package io.github.paohaijiao.bi.semantic.validation;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationPackageTest {

    /**
     * 校验语义校验器返回对应的语义错误码。
     *
     * <pre>
     *  字段重复等价于在同层 SELECT 中重复定义列，须以语义冲突拒绝
     * SELECT region, region FROM sales;  -- 重复字段 -> SEMANTIC_CONFLICT
     * </pre>
     */
    @Test
    void validatorReportsSemanticErrorCodes() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickBISemanticValidator.validate(null)).getErrorCode());
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition("ds-def-3", "订单数据集", "ds-3", "table");
        definition.addField(new JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true));
        assertDoesNotThrow(() -> JQuickBISemanticValidator.validate(definition));
        assertEquals(JQuickErrorCode.SEMANTIC_CONFLICT, assertThrows(JQuickBIException.class, () -> definition.addField(new JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true))).getErrorCode());
    }
}
