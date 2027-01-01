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

package io.github.paohaijiao.bi.interact;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.expr.JQuickSourceExpression;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.interact.dispatch.JQuickBIInteractionIdempotency;
import io.github.paohaijiao.bi.interact.handler.JQuickBIExpressionSupport;
import io.github.paohaijiao.bi.interact.handler.JQuickBILiteralExpression;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIInteractionEdgeTest {

    @Test
    void literalExpressionKeepsSourceAndRejectsBlankText() {
        JQuickExpression expression = new JQuickBILiteralExpression("region:EQUALS");
        assertEquals("region:EQUALS", expression.getSource());
        assertTrue(expression.isParsed());
        assertThrows(IllegalArgumentException.class, () -> new JQuickBILiteralExpression("  "));
    }

    @Test
    void expressionSupportPrefersCarriedExpressionAndValidatesSource() {
        JQuickExpression carried = new JQuickBILiteralExpression("amount:GREATER_THAN");
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("expression", carried);
        params.put("expressionSource", "amount > 100");
        assertSame(carried, JQuickBIExpressionSupport.expressionOf(params));
        assertEquals("field:EQUALS", JQuickBIExpressionSupport.simple("field", "EQUALS").getSource());

        JQuickExpression parsed = JQuickBIExpressionSupport.expressionOf(
                Collections.<String, Object>singletonMap("expressionSource", "amount > 100"));
        assertInstanceOf(JQuickSourceExpression.class, parsed);
        assertEquals("amount > 100", parsed.getSource());

        assertEquals(JQuickErrorCode.INTERACTION_REJECTED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIExpressionSupport.expressionOf(
                                Collections.<String, Object>singletonMap("expressionSource", "amount +")))
                        .getErrorCode());
    }

    @Test
    void idempotencySharesFirstResultAndRejectsFingerprintReuse() {
        JQuickBIInteractionIdempotency cache = new JQuickBIInteractionIdempotency();
        AtomicInteger calls = new AtomicInteger();
        JQuickInteractionResult first = cache.getOrCompute("trace-1", "fp-a", () -> result("r1"));
        JQuickInteractionResult second = cache.getOrCompute("trace-1", "fp-a", () -> {
            calls.incrementAndGet();
            return result("r2");
        });
        assertSame(first, second);
        assertEquals(0, calls.get());
        assertEquals(1, cache.size());

        assertEquals(JQuickErrorCode.INTERACTION_REJECTED,
                assertThrows(JQuickBIException.class,
                        () -> cache.getOrCompute("trace-1", "fp-b", () -> result("r3"))).getErrorCode());
        cache.clear();
        assertEquals(0, cache.size());
    }

    @Test
    void idempotencyEvictsOldestEntryAndDropsFailedComputations() {
        JQuickBIInteractionIdempotency cache = new JQuickBIInteractionIdempotency(1, 60000L);
        JQuickInteractionResult first = cache.getOrCompute("trace-1", "fp-a", () -> result("r1"));
        JQuickInteractionResult second = cache.getOrCompute("trace-2", "fp-b", () -> result("r2"));
        assertNotSame(first, second);
        assertEquals(2, cache.size());

        assertThrows(JQuickBIException.class, () -> cache.getOrCompute("trace-3", "fp-c", () -> {
            throw new IllegalStateException("处理失败");
        }));
        assertEquals(1, cache.size());
        assertEquals("r4", cache.getOrCompute("trace-3", "fp-c", () -> result("r4")).getId());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIInteractionIdempotency(0, 1000L)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> cache.getOrCompute(" ", "fp", () -> result("r4"))).getErrorCode());
    }

    private static JQuickInteractionResult result(String id) {
        JQuickInteractionResult result = new JQuickInteractionResult();
        result.setId(id);
        result.setStatus(JQuickInteractionStatus.SUCCESS);
        return result;
    }
}
