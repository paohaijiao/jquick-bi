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

package io.github.paohaijiao.bi.semantic.snapshot;

import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnapshotPackageTest {

    /**
     * 校验快照保留创建时刻的字段集合，不受后续变更影响。
     *
     * <pre>
     * -- 快照锁定当时的口径，后续新增字段不进入旧快照
     * -- 快照 v1: SELECT sku FROM inventory;
     * -- 当前 v2: SELECT sku, qty FROM inventory;
     * </pre>
     */
    @Test
    void snapshotKeepsFieldsAtCreationTime() {
        JQuickBIDataSetDefinition definition = new JQuickBIDataSetDefinition("ds-def-2", "库存数据集", "ds-2", "table");
        definition.addField(new JQuickFieldMeta("sku", "商品", JQuickDataType.STRING, true));
        JQuickBIDefinitionSnapshot snapshot = definition.createSnapshot();
        assertEquals(1, snapshot.getFields().size());
        definition.addField(new JQuickFieldMeta("qty", "数量", JQuickDataType.INTEGER, true));
        assertEquals(1, snapshot.getFields().size());
        assertTrue(definition.getSnapshot(snapshot.getVersion()).getFields().size() >= 1);
        assertThrows(RuntimeException.class, () -> definition.getSnapshot(Long.MAX_VALUE));
    }
}
