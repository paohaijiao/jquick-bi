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
package io.github.paohaijiao.bi.interact.dispatch;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;

import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 交互幂等缓存。同一追踪标识的重复请求共享首次处理结果。
 *
 * <p>线程安全：使用并发映射与原子标记协调首次计算，其余调用等待同一结果。</p>
 */
public final class JQuickBIInteractionIdempotency {

    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<String, Entry>();

    private final int maxEntries;

    private final long ttlMillis;

    /**
     * 创建默认幂等缓存，容量 512，有效期 5 分钟。
     */
    public JQuickBIInteractionIdempotency() {
        this(512, 300000L);
    }

    /**
     * 创建幂等缓存
     */
    public JQuickBIInteractionIdempotency(int maxEntries, long ttlMillis) {
        if (maxEntries < 1 || ttlMillis < 1L) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "幂等缓存参数必须大于 0");
        }
        this.maxEntries = maxEntries;
        this.ttlMillis = ttlMillis;
    }

    /**
     * 获取或计算交互结果
     */
    public JQuickInteractionResult getOrCompute(String key, String fingerprint, Callable<JQuickInteractionResult> loader) {
        if (key == null || key.trim().isEmpty() || fingerprint == null || loader == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "幂等参数缺失");
        }
        purge();
        final String requestFingerprint = fingerprint;
        Entry entry = entries.computeIfAbsent(key, new java.util.function.Function<String, Entry>() {
            @Override
            public Entry apply(String ignored) {
                return new Entry(requestFingerprint);
            }
        });
        if (!entry.fingerprint.equals(fingerprint)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "追踪标识已用于其他交互请求");
        }
        if (entry.claimed.compareAndSet(false, true)) {
            try {
                JQuickInteractionResult result = loader.call();
                if (result == null) {
                    throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "交互处理器未返回结果");
                }
                entry.future.complete(result);
                return result;
            } catch (Throwable failure) {
                entries.remove(key, entry);
                entry.future.completeExceptionally(failure);
                throw asBusinessFailure(failure);
            }
        }
        return await(entry, key);
    }

    /**
     * 清空缓存。
     */
    public void clear() {
        entries.clear();
    }

    /**
     * 返回当前缓存条目数。
     *
     * @return 条目数
     */
    public int size() {
        return entries.size();
    }

    private JQuickInteractionResult await(Entry entry, String key) {
        try {
            return entry.future.get();
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "等待交互结果时被中断: " + key, failure);
        } catch (ExecutionException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof JQuickBIException) {
                throw (JQuickBIException) cause;
            }
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "交互处理失败: " + key, cause);
        }
    }

    private JQuickBIException asBusinessFailure(Throwable failure) {
        if (failure instanceof JQuickBIException) {
            return (JQuickBIException) failure;
        }
        if (failure instanceof RuntimeException) {
            return JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "交互处理失败", failure);
        }
        return JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "交互处理失败", failure);
    }

    private void purge() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Entry> item : entries.entrySet()) {
            if (now - item.getValue().createdAt > ttlMillis) {
                entries.remove(item.getKey(), item.getValue());
            }
        }
        while (entries.size() > maxEntries) {
            String oldestKey = null;
            long oldestTime = Long.MAX_VALUE;
            for (Map.Entry<String, Entry> item : entries.entrySet()) {
                if (item.getValue().createdAt < oldestTime) {
                    oldestTime = item.getValue().createdAt;
                    oldestKey = item.getKey();
                }
            }
            if (oldestKey == null || !entries.remove(oldestKey, entries.get(oldestKey))) {
                break;
            }
        }
    }

    private static final class Entry {

        private final String fingerprint;

        private final long createdAt = System.currentTimeMillis();

        private final AtomicBoolean claimed = new AtomicBoolean();

        private final CompletableFuture<JQuickInteractionResult> future =
                new CompletableFuture<JQuickInteractionResult>();

        private Entry(String fingerprint) {
            this.fingerprint = fingerprint;
        }
    }
}
