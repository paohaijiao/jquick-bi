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

package io.github.paohaijiao.bi.interact.dispatch;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/interact/dispatch 包级业务测试：幂等缓存与分派器校验。 */
class DispatchPackageTest {

    /**
     * 校验幂等缓存对同一键共享首次结果，并拒绝复用追踪标识发起不同请求。
     */
    @Test
    void idempotencySharesFirstResultAndRejectsFingerprintReuse() {
        JQuickBIInteractionIdempotency cache = new JQuickBIInteractionIdempotency();
        AtomicInteger calls = new AtomicInteger();
        JQuickInteractionResult result = new JQuickInteractionResult();
        java.util.concurrent.Callable<JQuickInteractionResult> loader = () -> {
            calls.incrementAndGet();
            return result;
        };

        assertEquals(result, cache.getOrCompute("trace-1", "fp-a", loader));
        assertEquals(result, cache.getOrCompute("trace-1", "fp-a", loader));
        assertEquals(1, calls.get());
        assertEquals(1, cache.size());

        assertEquals(JQuickErrorCode.INTERACTION_REJECTED,
                assertThrows(JQuickBIException.class,
                        () -> cache.getOrCompute("trace-1", "fp-b", loader)).getErrorCode());
        cache.clear();
        assertEquals(0, cache.size());
    }

    /**
     * 校验分派器与幂等缓存的构造参数合法性。
     */
    @Test
    void dispatcherAndIdempotencyValidateArguments() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIInteractionDispatcher(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIInteractionIdempotency(0, 1000L)).getErrorCode());
        JQuickBIInteractionDispatcher dispatcher = new JQuickBIInteractionDispatcher();
        assertFalse(dispatcher.handlers().isEmpty());
    }
}
