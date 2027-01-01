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

package io.github.paohaijiao.bi.query.adapter;

import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.query.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/query/adapter 包级业务测试。 */
class AdapterPackageTest {

    /**
     * 校验连接器类型由数据源配置推导得出。
     */
    @Test
    void connectorTypeIsDerivedFromDataSourceConfig() {
        assertEquals("CURL", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("ds-rest", JQuickDataSourceType.REST, null, false)));
        assertEquals("H2", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("ds-h2", JQuickDataSourceType.DATABASE, "h2", false)));
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, "MYSQL"));
        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.FILE, "MYSQL"));
        assertThrows(RuntimeException.class,
                () -> JQuickBIConnectorTypeResolver.resolve(null));
    }

    /**
     * 校验元数据追踪表与列信息。
     */
    @Test
    void metadataTracksTablesAndColumns() {
        JQuickBIDataSourceMetadata metadata = new JQuickBIDataSourceMetadata(
                "ds-1", "H2", true, "本地库");
        metadata.addTable("sales", Arrays.asList("region", "amount"));
        assertEquals(Arrays.asList("sales"), metadata.getTables());
        assertEquals(Arrays.asList("region", "amount"), metadata.getColumns("sales"));
        assertTrue(metadata.getColumns("unknown").isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> metadata.getTables().add("other"));
    }
}
