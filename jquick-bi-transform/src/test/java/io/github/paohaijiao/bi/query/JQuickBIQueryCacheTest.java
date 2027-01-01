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
package io.github.paohaijiao.bi.query;

import io.github.paohaijiao.bi.query.cache.JQuickBIInMemoryQueryCache;
import io.github.paohaijiao.bi.query.cache.JQuickBIQueryCacheKey;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JQuickBIQueryCacheTest {

    @Test
    void tenantAndDataSourceAreIsolatedInCacheKeys() {
        String tenantAKey = key("tenant-a", "ds-1").toString();
        String tenantBKey = key("tenant-b", "ds-1").toString();
        String otherDataSourceKey = key("tenant-a", "ds-2").toString();
        JQuickBIInMemoryQueryCache cache = new JQuickBIInMemoryQueryCache();

        cache.put(tenantAKey, JQuickBITestSupport.biDataSet("a"), 60000L);
        cache.put(tenantBKey, JQuickBITestSupport.biDataSet("b"), 60000L);
        cache.put(otherDataSourceKey, JQuickBITestSupport.biDataSet("c"), 60000L);

        assertEquals("a", cache.get(tenantAKey).getName());
        assertEquals("b", cache.get(tenantBKey).getName());
        assertEquals("c", cache.get(otherDataSourceKey).getName());

        cache.invalidateByTenant("tenant-a");
        assertNull(cache.get(tenantAKey));
        assertNull(cache.get(otherDataSourceKey));
        assertNotNull(cache.get(tenantBKey));

        cache.put(tenantAKey, JQuickBITestSupport.biDataSet("a2"), 60000L);
        cache.put(otherDataSourceKey, JQuickBITestSupport.biDataSet("c2"), 60000L);
        cache.invalidateByDataSource("ds-1");
        assertNull(cache.get(tenantAKey));
        assertNull(cache.get(tenantBKey));
        assertEquals("c2", cache.get(otherDataSourceKey).getName());
    }

    @Test
    void invalidatesByDataSetAndEvictsLeastRecentlyUsed() {
        JQuickBIInMemoryQueryCache cache = new JQuickBIInMemoryQueryCache(2);
        String first = key("tenant-a", "ds-1").toString();
        String second = key("tenant-a", "ds-2").toString();
        String third = key("tenant-a", "ds-3").toString();
        cache.put(first, JQuickBITestSupport.biDataSet("first"), 60000L);
        cache.put(second, JQuickBITestSupport.biDataSet("second"), 60000L);
        assertNotNull(cache.get(first));
        cache.put(third, JQuickBITestSupport.biDataSet("third"), 60000L);

        assertNull(cache.get(second));
        assertNotNull(cache.get(first));
        assertNotNull(cache.get(third));

        cache.invalidateByDataSet(JQuickBITestSupport.DATA_SET_ID);
        assertEquals(0, cache.size());
    }

    @Test
    void expiredEntriesAreNotReturned() throws Exception {
        JQuickBIInMemoryQueryCache cache = new JQuickBIInMemoryQueryCache();
        String key = key("tenant-a", "ds-1").toString();
        cache.put(key, JQuickBITestSupport.biDataSet("short"), 1L);
        Thread.sleep(10L);

        assertNull(cache.get(key));
    }

    private static JQuickBIQueryCacheKey key(String tenantId, String dataSourceId) {
        return JQuickBIQueryCacheKey.create(tenantId, dataSourceId,
                JQuickBITestSupport.DATA_SET_ID, "SELECT field(x) -> x:string FROM H2()",
                Collections.<String, Object>emptyMap(), "permission");
    }
}
