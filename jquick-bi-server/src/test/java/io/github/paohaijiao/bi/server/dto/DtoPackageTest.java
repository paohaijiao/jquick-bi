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

package io.github.paohaijiao.bi.server.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/server/dto 包级业务测试。
 */
class DtoPackageTest {

    /**
     * 校验成功与失败响应均携带追踪标识。
     */
    @Test
    void successAndFailureResponsesCarryTraceId() {
        JQuickApiResponse<String> ok = JQuickApiResponse.ok("done", "trace-1");
        assertTrue(ok.isSuccess());
        assertEquals("done", ok.getData());
        assertEquals("trace-1", ok.getTraceId());

        JQuickApiResponse<String> fail = JQuickApiResponse.fail("BI-400", "参数错误", "trace-2");
        assertFalse(fail.isSuccess());
        assertEquals("BI-400", fail.getCode());
        assertEquals("trace-2", fail.getTraceId());
    }
}
