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
package io.github.paohaijiao.bi.core.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 行类型继承父类转换能力与下标增强的测试。
 */
class JQuickBIRowInheritanceTest {

    @Test
    void rowIsAssignableToParentImplementation() {
        JQuickBIRow row = row();
        assertTrue(row instanceof com.github.paohaijiao.statement.JQuickRow);
        assertEquals(3, row.size());
    }

    @Test
    void inheritedConversionsReadValuesByColumnName() {
        JQuickBIRow row = row();
        assertEquals(Integer.valueOf(7), row.getInt("count"));
        assertEquals("订单", row.getObject("name"));
        assertEquals(LocalDate.of(2026, 12, 13), row.getLocalDate("day"));
    }

    @Test
    void enhancedGetAsRejectsTypeMismatch() {
        JQuickBIRow row = row();
        assertEquals("订单", row.getAs("name", String.class));
        assertEquals(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                assertThrows(JQuickBIException.class, () -> row.getAs("count", String.class)).getErrorCode());
    }

    @Test
    void indexAccessUsesExplicitColumnOrder() {
        JQuickBIRow row = row();
        assertEquals("订单", row.get(0));
        assertEquals(7, row.get(2));
        assertEquals(1, row.indexOf("day"));
    }

    @Test
    void immutableCopyRejectsInheritedMapMutations() {
        JQuickBIRow copy = row().immutableCopy();
        assertTrue(copy.isImmutable());
        assertFalse(copy.isNull("name"));
        assertThrows(UnsupportedOperationException.class, () -> copy.put("name", "其他"));
        assertThrows(UnsupportedOperationException.class, () -> copy.remove("name"));
        assertThrows(UnsupportedOperationException.class, copy::clear);
    }

    @Test
    void dataSetConvertsFirstTableToParentStructure() {
        JQuickBIColumn column = new JQuickBIColumn("name", "名称", JQuickDataType.STRING, false, 0);
        JQuickBIRow single = new JQuickBIRow(
                Collections.singletonList("name"), Collections.<Object>singletonList("订单"));
        JQuickBIDataSet dataSet = new JQuickBIDataSet("sales",
                new JQuickBIDataTable("orders", Collections.singletonList(column), Collections.singletonList(single)));

        com.github.paohaijiao.statement.JQuickDataSet converted = dataSet.toStatementDataSet();
        assertEquals(1, converted.getColumns().size());
        assertEquals("name", converted.getColumns().get(0).getName());
        assertEquals(String.class, converted.getColumns().get(0).getType());
        assertEquals("订单", converted.first().getString("name"));
    }

    private static JQuickBIRow row() {
        return new JQuickBIRow(
                Arrays.asList("name", "day", "count"),
                Arrays.<Object>asList("订单", "2026-12-13", 7));
    }
}
