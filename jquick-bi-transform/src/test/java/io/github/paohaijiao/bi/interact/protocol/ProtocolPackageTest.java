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

package io.github.paohaijiao.bi.interact.protocol;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/interact/protocol 包级业务测试。 */
class ProtocolPackageTest {

    /**
     * 校验校验器接受合法筛选并拒绝缺失条件。
     */
    @Test
    void validatorAcceptsFilterAndRejectsMissingCondition() {
        JQuickBIContext context = JQuickBIContext.builder().tenantId("tenant-1").build();
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("field", "amount");
        params.put("value", 12);
        JQuickInteraction interaction = JQuickBIInteractionFactory.fromEvent(
                "filter", "chart-1", context, params);
        assertDoesNotThrow(() -> JQuickBIInteractionValidator.validate(interaction, context));
        assertTrue(JQuickBIInteractionValidator.has(params, "field"));

        Map<String, Object> empty = new LinkedHashMap<String, Object>();
        empty.put("field", "amount");
        JQuickInteraction missing = JQuickBIInteractionFactory.fromEvent(
                "filter", "chart-1", context, empty);
        assertThrows(JQuickBIException.class,
                () -> JQuickBIInteractionValidator.validate(missing, context));
        assertEquals(interaction.getTraceId(), JQuickBIInteractionCodec.deserialize(
                JQuickBIInteractionCodec.serialize(interaction), context).getTraceId());
    }
}
