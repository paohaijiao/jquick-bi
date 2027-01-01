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

package io.github.paohaijiao.bi.query.proxy;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.query.JQuickBITestSupport;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryExecutor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/query/proxy 包级业务测试。 */
class ProxyPackageTest {

    /**
     * 校验代理要求提供接口并描述自身。
     */
    @Test
    void proxyRequiresInterfaceAndDescribesItself() {
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> JQuickBIQueryServiceProxy.create(
                        String.class, new JQuickBIQueryExecutor(),
                        JQuickBITestSupport.context("tenant-1"))).getErrorCode());
        SalesQueryService service = JQuickBIQueryServiceProxy.create(
                SalesQueryService.class, new JQuickBIQueryExecutor(),
                JQuickBITestSupport.context("tenant-1"));
        assertTrue(service.toString().contains(SalesQueryService.class.getName()));
    }

    private interface SalesQueryService {

        JQuickBIDataSet query(JQuickQueryRequest request);
    }
}
