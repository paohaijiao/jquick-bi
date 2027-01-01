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

package io.github.paohaijiao.bi.query.plan;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/query/plan 包级业务测试：逻辑字段映射与逻辑查询不可变视图。 */
class PlanPackageTest {

    /**
     * 校验逻辑字段按 JSON 路径或源字段映射，并校验名称与类型必填。
     */
    @Test
    void logicalFieldResolvesJsonPathOrSourceAndValidates() {
        JQuickBILogicalField plain = new JQuickBILogicalField("amount", "amt", JQuickDataType.DOUBLE);
        assertFalse(plain.isJsonPath());
        assertEquals("amt", plain.mappingSource());

        JQuickBILogicalField json = new JQuickBILogicalField(
                "city", "城市", "payload", "$.addr.city", JQuickDataType.STRING, null, null);
        assertTrue(json.isJsonPath());
        assertEquals("$.addr.city", json.mappingSource());

        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBILogicalField(" ", "x", JQuickDataType.STRING))
                        .getErrorCode());
    }

    /**
     * 校验逻辑查询暴露只读集合并校验分页参数。
     */
    @Test
    void logicalQueryExposesReadOnlyCollectionsAndValidatesPaging() {
        JQuickBILogicalQuery query = new JQuickBILogicalQuery();
        query.setDataSourceId("ds-1");
        query.addField(new JQuickBILogicalField("amount", "amt", JQuickDataType.DOUBLE));
        query.setVariable("rate", 0.06);
        assertEquals(1, query.getFields().size());
        assertEquals(1, query.getVariables().size());
        assertTrue(query.getAllowedVariables().contains("rate"));
        assertThrows(UnsupportedOperationException.class,
                () -> query.getFields().add(new JQuickBILogicalField()));
        assertEquals(1, query.getPageNo());
        assertEquals(1000, query.getPageSize());

        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> query.setPageNo(0)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> query.addConnectorProperty("bad-name", 1)).getErrorCode());
    }

    /**
     * 校验 copyFor 合并本次请求参数且不修改原逻辑查询。
     */
    @Test
    void copyForMergesRequestWithoutMutatingOriginal() {
        JQuickBILogicalQuery query = new JQuickBILogicalQuery();
        query.setDataSetDefinitionId("ds-def");
        query.setDataSourceId("ds-1");
        query.setVariable("rate", 0.06);

        JQuickQueryRequest request = JQuickQueryRequest.builder()
                .dataSetDefinitionId("ds-def")
                .build();
        request.setVariables(java.util.Collections.<String, Object>singletonMap("limit", 10));
        JQuickBILogicalQuery copy = query.copyFor(request);
        assertEquals(0.06, copy.getVariables().get("rate"));
        assertEquals(10, copy.getVariables().get("limit"));
        assertEquals(1, query.getVariables().size());
    }
}
