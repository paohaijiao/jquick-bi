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

package io.github.paohaijiao.bi.query.exec;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.query.plan.JQuickBIQueryPlanRegistry;
import io.github.paohaijiao.bi.query.registry.JQuickBIDataSourceRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/query/exec 包级业务测试：执行器标识、支持性与构造校验。 */
class ExecPackageTest {

    /**
     * 校验查询执行器仅对存在连接器适配器的数据源返回支持。
     */
    @Test
    void executorSupportsDataSourcesWithAdapter() {
        JQuickBIQueryExecutor executor = new JQuickBIQueryExecutor();
        assertEquals("query.default", executor.getId());
        assertFalse(executor.supports(null));

        JQuickDataSourceConfig config = new JQuickDataSourceConfig();
        config.setId("ds-rest");
        config.setType(JQuickDataSourceType.REST);
        assertTrue(executor.supports(config));
    }

    /**
     * 校验查询执行器拒绝 null 注册中心与负数慢查询阈值。
     */
    @Test
    void executorRejectsNullRegistriesAndNegativeSlowThreshold() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIQueryExecutor(null, new JQuickBIQueryPlanRegistry()))
                        .getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIQueryExecutor(new JQuickBIDataSourceRegistry(),
                                new JQuickBIQueryPlanRegistry(), null, null, -1L)).getErrorCode());
    }
}
