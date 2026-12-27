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

package io.github.paohaijiao.bi.server.service;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * io/github/paohaijiao/bi/server/service 包级业务测试：画布服务存储校验。
 */
class ServicePackageTest {

    /**
     * 校验画布服务的存储依赖与画布标识非空校验。
     */
    @Test
    void canvasServiceValidatesStorageAndCanvasId() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickCanvasService(null)).getErrorCode());

        JQuickCanvasService service = new JQuickCanvasService(
                new io.github.paohaijiao.bi.server.JQuickBITestStorage());
        assertEquals("canvas", JQuickCanvasService.NAMESPACE);
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> service.load(" ")).getErrorCode());
        assertEquals(JQuickErrorCode.CANVAS_NOT_FOUND,
                assertThrows(JQuickBIException.class,
                        () -> service.load("missing-canvas")).getErrorCode());
    }
}
