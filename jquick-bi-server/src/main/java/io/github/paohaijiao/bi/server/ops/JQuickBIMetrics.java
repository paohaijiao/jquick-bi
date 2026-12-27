/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.server.ops;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 请求与渲染指标。仅记录聚合数值，不保存请求内容。
 */
public class JQuickBIMetrics {

    private final AtomicLong requests = new AtomicLong();

    private final AtomicLong failures = new AtomicLong();

    private final AtomicLong renderNanos = new AtomicLong();

    private final AtomicLong renderCount = new AtomicLong();

    private final AtomicLong queryNanos = new AtomicLong();

    private final AtomicLong queryCount = new AtomicLong();

    private final AtomicLong slowQueries = new AtomicLong();

    private final AtomicLong cacheHits = new AtomicLong();

    private final AtomicLong cacheMisses = new AtomicLong();

    private static double average(long nanos, long count) {
        return count == 0 ? 0D : nanos / (double) count / 1000000D;
    }

    public void recordRequest(boolean success) {
        requests.incrementAndGet();
        if (!success) {
            failures.incrementAndGet();
        }
    }

    public void recordRender(long nanos) {
        renderNanos.addAndGet(Math.max(0L, nanos));
        renderCount.incrementAndGet();
    }

    public void recordQuery(long nanos, boolean cacheHit, boolean slow) {
        queryNanos.addAndGet(Math.max(0L, nanos));
        queryCount.incrementAndGet();
        if (cacheHit) {
            cacheHits.incrementAndGet();
        } else {
            cacheMisses.incrementAndGet();
        }
        if (slow) {
            slowQueries.incrementAndGet();
        }
    }

    /**
     * 返回指标快照。
     *
     * @return 指标映射
     */
    public Map<String, Object> snapshot() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("requests", requests.get());
        result.put("failures", failures.get());
        result.put("avgRenderMillis", average(renderNanos.get(), renderCount.get()));
        result.put("avgQueryMillis", average(queryNanos.get(), queryCount.get()));
        result.put("slowQueries", slowQueries.get());
        long hits = cacheHits.get();
        long misses = cacheMisses.get();
        result.put("cacheHitRate", hits + misses == 0 ? 0D : (double) hits / (hits + misses));
        return result;
    }
}
