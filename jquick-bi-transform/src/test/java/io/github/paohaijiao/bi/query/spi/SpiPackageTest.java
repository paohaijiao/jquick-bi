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

package io.github.paohaijiao.bi.query.spi;

import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.query.JQuickBITestSupport;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDefaultConnectorAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/query/spi 包级业务测试。 */
class SpiPackageTest {

    /**
     * 校验默认连接器适配器支持已配置的数据库数据源。
     */
    @Test
    void defaultAdapterSupportsConfiguredDatabaseSources() {
        JQuickBIDefaultConnectorAdapter adapter = new JQuickBIDefaultConnectorAdapter();
        assertNotNull(adapter.getId());
        assertTrue(adapter.supports(JQuickBITestSupport.config(
                "ds-h2", JQuickDataSourceType.DATABASE, "H2", false)));
        assertFalse(adapter.supports(null));
    }
}
