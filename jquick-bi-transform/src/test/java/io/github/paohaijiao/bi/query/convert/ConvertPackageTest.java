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

package io.github.paohaijiao.bi.query.convert;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/query/convert 包级业务测试。 */
class ConvertPackageTest {

    /**
     * 校验占位符仅提取一次且需要权限。
     */
    @Test
    void placeholdersAreExtractedOnceAndPermissionIsRequired() {
        assertEquals(Arrays.asList("tenantId", "region"),
                JQuickBIConnectorQueryBuilder.placeholders(
                        "SELECT {tenantId}, {region}, {tenantId} FROM t"));
        assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIConnectorQueryBuilder.build(
                                io.github.paohaijiao.bi.query.JQuickBITestSupport.plan(), null))
                        .getErrorCode());
    }
}
