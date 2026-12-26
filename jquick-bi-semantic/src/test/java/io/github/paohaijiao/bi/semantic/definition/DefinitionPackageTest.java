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

package io.github.paohaijiao.bi.semantic.definition;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefinitionPackageTest {

    /**
     * 校验变更推进版本号且历史快照仍可读取。
     *
     * <pre>
     * -- v1: SELECT region FROM sales;
     * -- v2: SELECT region, amount FROM sales;  -- 新增字段后版本 +1
     * </pre>
     */
    @Test
    void mutationsAdvanceVersionAndSnapshotsRemainReadable() {
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition("ds-def-1", "销售数据集", "ds-1", "table");
        long initial = definition.getVersion();
        definition.addField(new JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true));
        assertTrue(definition.getVersion() > initial);
        assertEquals(1, definition.getFields().size());
        assertEquals("region", definition.getSnapshot(definition.getVersion()).getFields().get(0).getName());
        assertThrows(JQuickBIException.class, () -> definition.addField(new JQuickFieldMeta("region", "地区", JQuickDataType.STRING, true)));
        assertEquals(JQuickErrorCode.SEMANTIC_CONFLICT, assertThrows(JQuickBIException.class, () -> definition.checkVersion(initial)).getErrorCode());
    }

    /**
     * 校验按快照还原历史口径，以及失败的变更自动回滚。
     *
     * <pre>
     * -- definitionAt(v1) 复现旧口径；重复字段变更回滚，版本不推进
     * -- v1: SELECT sku FROM inventory;
     * -- v2: SELECT sku, qty FROM inventory;  -- 定义还原/回滚按版本定位
     * </pre>
     */
    @Test
    void definitionAtRestoresHistoricalFieldsAndFailedMutationRollsBack() {
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition("ds-def-hist", "库存数据集", "ds-hist", "table");
        definition.addField(new JQuickFieldMeta("sku", "商品", JQuickDataType.STRING, true));
        long versionAfterSku = definition.getVersion();
        definition.addField(new JQuickFieldMeta("qty", "数量", JQuickDataType.INTEGER, true));
        assertEquals(2, definition.getFields().size());
        assertEquals(1, definition.definitionAt(versionAfterSku).getFields().size());
        long versionBeforeFailure = definition.getVersion();
        assertEquals(JQuickErrorCode.SEMANTIC_CONFLICT, assertThrows(JQuickBIException.class,
                        () -> definition.addField(new JQuickFieldMeta("sku", "商品", JQuickDataType.STRING, true)))
                        .getErrorCode());
        assertEquals(versionBeforeFailure, definition.getVersion());
        assertEquals(2, definition.getFields().size());
    }
}
