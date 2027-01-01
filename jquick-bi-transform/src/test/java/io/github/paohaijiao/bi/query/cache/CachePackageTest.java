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

package io.github.paohaijiao.bi.query.cache;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/query/cache 包级业务测试：缓存读写、容量淘汰与失效。 */
class CachePackageTest {

    /**
     * 校验缓存写入、读取与按 key 失效的基本行为。
     */
    @Test
    void cacheStoresAndInvalidatesDataSet() {
        JQuickBIInMemoryQueryCache cache = new JQuickBIInMemoryQueryCache(2);
        assertEquals("query.inMemory", cache.getId());
        JQuickBIDataSet dataSet = new JQuickBIDataSet();

        cache.put("k1", dataSet, 0L);
        assertNotNull(cache.get("k1"));
        assertEquals(1, cache.size());
        cache.invalidate("k1");
        assertNull(cache.get("k1"));
        assertEquals(0, cache.size());
    }

    /**
     * 校验缓存按最近最少使用淘汰，并校验容量与参数合法性。
     */
    @Test
    void cacheEvictsLeastRecentlyUsedAndValidatesArguments() {
        JQuickBIInMemoryQueryCache cache = new JQuickBIInMemoryQueryCache(2);
        JQuickBIDataSet dataSet = new JQuickBIDataSet();
        cache.put("a", dataSet, 0L);
        cache.put("b", dataSet, 0L);
        cache.get("a");
        cache.put("c", dataSet, 0L);
        assertNotNull(cache.get("a"));
        assertNull(cache.get("b"));

        assertEquals(JQuickErrorCode.CACHE_UNAVAILABLE,
                assertThrows(JQuickBIException.class,
                        () -> new JQuickBIInMemoryQueryCache(0)).getErrorCode());
        assertEquals(JQuickErrorCode.CACHE_UNAVAILABLE,
                assertThrows(JQuickBIException.class,
                        () -> cache.put("", dataSet, 0L)).getErrorCode());
        assertEquals(JQuickErrorCode.CACHE_UNAVAILABLE,
                assertThrows(JQuickBIException.class,
                        () -> cache.put("k", null, 0L)).getErrorCode());
    }
}
