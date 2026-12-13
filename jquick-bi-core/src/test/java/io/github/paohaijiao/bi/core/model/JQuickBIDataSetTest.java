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
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 数据承载模型的类型取值、不可变视图与 JSON 往返一致性测试。
 */
class JQuickBIDataSetTest {

    @Test
    void typedAccessReadsValuesByNameAndIndex() {
        long timestamp = 1765000000000L;
        JQuickBIRow row = row(Arrays.asList("name", "amount", "count", "active", "created"),
                Arrays.<Object>asList("订单", 12.5d, 7, Boolean.TRUE, timestamp));

        assertEquals("订单", row.getString("name"));
        assertEquals(12.5d, row.getDouble("amount"), 0.0001d);
        assertEquals(7, row.getInteger("count").intValue());
        assertEquals(7L, row.getLong("count").longValue());
        assertTrue(row.getBoolean("active"));
        assertEquals(timestamp, row.getDate("created").getTime());
        assertEquals(7, row.get(2));
        assertFalse(row.isNull("name"));
    }

    @Test
    void immutableViewDoesNotReflectSourceChanges() {
        JQuickBIDataTable table = table();
        JQuickBIDataSet source = new JQuickBIDataSet("sales", table);
        JQuickBIDataSet view = source.immutableView();

        source.firstTable().addRow(row(
                Arrays.asList("name", "amount"), Arrays.<Object>asList("追加", 1.0d)));
        assertEquals(1, view.firstTable().rowCount());
        assertThrows(UnsupportedOperationException.class, () -> view.getRows().clear());
        assertThrows(UnsupportedOperationException.class, () -> view.firstTable().getColumns().clear());
    }

    @Test
    void jsonRoundTripRestoresSchemaAndValues() {
        JQuickBIDataSet source = dataset();
        source.setMetadata(metadata("owner", "bi-team"));

        String json = JQuickJsonUtils.toJson(source);
        assertTrue(json.contains("\"name\":\"sales\""));
        JQuickBIDataSet restored = JQuickJsonUtils.fromJson(json, JQuickBIDataSet.class);

        assertNotNull(restored);
        assertEquals("sales", restored.getName());
        assertEquals(1, restored.tableCount());
        assertEquals("orders", restored.firstTable().getName());
        assertEquals(2, restored.firstTable().columnCount());
        assertEquals(JQuickDataType.STRING, restored.firstTable().getColumns().get(0).getDataType());
        assertEquals(JQuickDataType.DOUBLE, restored.firstTable().getColumns().get(1).getDataType());
        assertEquals(1, restored.firstTable().rowCount());
        assertEquals("订单", restored.firstTable().getRow(0).getString("name"));
        assertEquals(12.5d, restored.firstTable().getRow(0).getDouble("amount"), 0.0001d);
        assertEquals("bi-team", restored.getMetadata().get("owner"));
    }

    @Test
    void duplicateColumnNamesAndRowMismatchAreRejected() {
        List<JQuickBIColumn> columns = Arrays.asList(
                new JQuickBIColumn("name", "名称", JQuickDataType.STRING, false, 0),
                new JQuickBIColumn("name", "重复", JQuickDataType.STRING, false, 1));
        assertEquals(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIDataTable("orders", columns, Collections.<JQuickBIRow>emptyList())).getErrorCode());

        JQuickBIDataTable table = table();
        assertEquals(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                assertThrows(JQuickBIException.class,
                        () -> table.addRow(row(Collections.singletonList("name"),
                                Collections.<Object>singletonList("单列")))).getErrorCode());
    }

    @Test
    void missingColumnAndOutOfBoundsAccessThrowCategorizedException() {
        JQuickBIRow row = row(Arrays.asList("name", "amount"), Arrays.<Object>asList("订单", 12.5d));
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> row.get("missing")).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> row.get(9)).getErrorCode());
    }

    @Test
    void dataTypeResolutionAcceptsAliases() {
        assertEquals(JQuickDataType.STRING, JQuickDataType.resolve("text"));
        assertEquals(JQuickDataType.INTEGER, JQuickDataType.resolve("INT"));
        assertEquals(JQuickDataType.DATETIME, JQuickDataType.resolve("timestamp"));
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> JQuickDataType.resolve("unknown-type")).getErrorCode());
    }

    private static JQuickBIRow row(List<String> names, List<Object> values) {
        return new JQuickBIRow(new ArrayList<String>(names), new ArrayList<Object>(values));
    }

    private static JQuickBIDataTable table() {
        List<JQuickBIColumn> columns = Arrays.asList(
                new JQuickBIColumn("name", "名称", JQuickDataType.STRING, false, 0),
                new JQuickBIColumn("amount", "金额", JQuickDataType.DOUBLE, true, 1));
        JQuickBIRow row = row(Arrays.asList("name", "amount"), Arrays.<Object>asList("订单", 12.5d));
        return new JQuickBIDataTable("orders", columns, Collections.singletonList(row));
    }

    private static JQuickBIDataSet dataset() {
        return new JQuickBIDataSet("sales", table());
    }

    private static Map<String, Object> metadata(String key, String value) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put(key, value);
        return result;
    }
}
