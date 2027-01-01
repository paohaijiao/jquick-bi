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

package io.github.paohaijiao.bi.store.version;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/store/version 包级业务测试：默认版本策略校验。 */
class VersionPackageTest {

    /**
     * 校验默认策略对命名空间、标识、版本与文档的校验。
     */
    @Test
    void defaultPolicyValidatesNamespaceIdVersionAndDocument() {
        JQuickDefaultDocumentPolicy policy = new JQuickDefaultDocumentPolicy();
        Map<String, Object> document = new LinkedHashMap<String, Object>();
        document.put("title", "看板");
        assertDoesNotThrow(() -> policy.validate("canvas", "c1", 1L, document, null));

        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> policy.validate("canvas", "c1", 0L, document, null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> policy.validate("../canvas", "c1", 1L, document, null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> policy.validate("canvas", "c1", 1L, null, null)).getErrorCode());
    }
}
