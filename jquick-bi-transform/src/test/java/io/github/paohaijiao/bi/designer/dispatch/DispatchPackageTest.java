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

package io.github.paohaijiao.bi.designer.dispatch;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/designer/dispatch 包级业务测试。 */
class DispatchPackageTest {

    /**
     * 校验编辑校验器拒绝危险值。
     */
    @Test
    void editValidatorRejectsDangerousValues() {
        JQuickBIEditValidator.checkValues("afterValue",
                Collections.<String, Object>singletonMap("text", "普通文本"));
        assertEquals(JQuickErrorCode.EDIT_COMMAND_INVALID,
                assertThrows(JQuickBIException.class, () -> JQuickBIEditValidator.checkValues(
                        "afterValue", Collections.<String, Object>singletonMap(
                                "text", "<script>alert(1)</script>"))).getErrorCode());
    }
}
