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
package io.github.paohaijiao.bi.query.exec;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.query.JQuickQueryResultMeta;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryCache;
import io.github.paohaijiao.bi.core.spi.query.JQuickQueryExecutor;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.query.adapter.JQuickBIConnectorRequest;
import io.github.paohaijiao.bi.query.cache.JQuickBIInMemoryQueryCache;
import io.github.paohaijiao.bi.query.cache.JQuickBIQueryCacheKey;
import io.github.paohaijiao.bi.query.convert.JQuickBIConnectorQueryBuilder;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionInjector;
import io.github.paohaijiao.bi.query.permission.JQuickBIPermissionPlan;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIQueryPlanRegistry;
import io.github.paohaijiao.bi.query.registry.JQuickBIDataSourceRegistry;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 查询执行器。统一完成权限注入、变量绑定、缓存、超时与结果元信息记录。
 */
public class JQuickBIQueryExecutor implements JQuickQueryExecutor {

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "jquick-bi-query");
        thread.setDaemon(true);
        return thread;
    });

    private static final long DEFAULT_CACHE_TTL = 300000L;

    private static final long DEFAULT_SLOW_THRESHOLD = 1000L;

    private final JQuickBIDataSourceRegistry dataSourceRegistry;

    private final JQuickBIQueryPlanRegistry planRegistry;

    private final JQuickQueryCache cache;

    private final JQuickAuditSink auditSink;

    private final JQuickBIPermissionInjector permissionInjector = new JQuickBIPermissionInjector();

    private final long slowThresholdMillis;

    public JQuickBIQueryExecutor() {
        this(new JQuickBIDataSourceRegistry(), new JQuickBIQueryPlanRegistry());
    }

    public JQuickBIQueryExecutor(JQuickBIDataSourceRegistry dataSourceRegistry, JQuickBIQueryPlanRegistry planRegistry) {
        this(dataSourceRegistry, planRegistry, defaultCache(), defaultAuditSink(), DEFAULT_SLOW_THRESHOLD);
    }

    public JQuickBIQueryExecutor(JQuickBIDataSourceRegistry dataSourceRegistry, JQuickBIQueryPlanRegistry planRegistry, JQuickQueryCache cache, JQuickAuditSink auditSink, long slowThresholdMillis) {
        if (dataSourceRegistry == null || planRegistry == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据源与查询计划注册中心不能为空");
        }
        if (slowThresholdMillis < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "慢查询阈值不能为负数");
        }
        this.dataSourceRegistry = dataSourceRegistry;
        this.planRegistry = planRegistry;
        this.cache = cache;
        this.auditSink = auditSink;
        this.slowThresholdMillis = slowThresholdMillis;
    }

    @Override
    public String getId() {
        return "query.default";
    }

    @Override
    public boolean supports(JQuickDataSourceConfig config) {
        if (config == null) {
            return false;
        }
        try {
            return dataSourceRegistry.findAdapter(config) != null;
        } catch (JQuickBIException error) {
            return false;
        }
    }

    @Override
    public JQuickBIDataSet execute(JQuickQueryRequest request, JQuickBIContext context) {
        return executeOutcome(request, context, null).getDataSet();
    }

    public JQuickBIQueryOutcome executeOutcome(JQuickQueryRequest request, JQuickBIContext context, JQuickDataPermission permission) {
        if (request == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询请求与上下文不能为空");
        }
        long start = System.currentTimeMillis();
        JQuickBILogicalQuery template = planRegistry.find(request);
        if (template == null) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "找不到数据集对应的查询计划");
        }
        JQuickBILogicalQuery plan = template.copyFor(request);
        JQuickDataSourceConfig config = dataSourceRegistry.get(plan.getDataSourceId());
        JQuickBIPermissionPlan permissionPlan = permissionInjector.resolve(plan, context, permission);
        String connectorQuery = JQuickBIConnectorQueryBuilder.build(plan, permissionPlan);
        Map<String, Object> variables = JQuickBIVariableBinder.bind(plan, context, permissionPlan);
        JQuickBIVariableBinder.validate(connectorQuery, variables);
        JQuickBIQueryCacheKey key = JQuickBIQueryCacheKey.create(context.getTenantId(), config.getId(), plan.getDataSetDefinitionId(), connectorQuery, variables, permissionPlan.getCanonical());
        if (cache != null && config.isCacheEnabled()) {
            JQuickBIDataSet cached = cache.get(key.toString());
            if (cached != null) {
                JQuickQueryResultMeta meta = createMeta(request, plan, config, cached, System.currentTimeMillis() - start, true);
                return new JQuickBIQueryOutcome(cached, meta);
            }
        }

        JQuickBIConnectorAdapter adapter = dataSourceRegistry.findAdapter(config);
        JQuickBIConnectorRequest connectorRequest = new JQuickBIConnectorRequest(config, plan, permissionPlan, connectorQuery, timeoutOf(request, context, plan));
        FutureTask<JQuickBIDataSet> task = new FutureTask<JQuickBIDataSet>(() -> adapter.execute(connectorRequest, context, variables));
        EXECUTOR.execute(task);
        JQuickBIDataSet dataSet;
        try {
            dataSet = task.get(connectorRequest.getTimeoutMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException error) {
            task.cancel(true);
            throw JQuickBIException.of(JQuickErrorCode.QUERY_TIMEOUT, "查询执行超时");
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            task.cancel(true);
            throw JQuickBIException.of(JQuickErrorCode.QUERY_TIMEOUT, "查询执行被中断");
        } catch (ExecutionException error) {
            throw translate(error.getCause());
        }
        if (dataSet == null) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "查询执行未返回数据集");
        }
        dataSet = dataSet.immutableView();
        if (cache != null && config.isCacheEnabled()) {
            cache.put(key.toString(), dataSet, cacheTtlOf(config));
        }
        long elapsed = System.currentTimeMillis() - start;
        JQuickQueryResultMeta meta = createMeta(request, plan, config, dataSet, elapsed, false);
        if (elapsed >= slowThresholdMillis) {
            JQuickBISlowQueryMonitor.record(auditSink, meta, context, config.getType().name());
        }
        return new JQuickBIQueryOutcome(dataSet, meta);
    }

    private static JQuickQueryResultMeta createMeta(JQuickQueryRequest request, JQuickBILogicalQuery plan, JQuickDataSourceConfig config, JQuickBIDataSet dataSet, long elapsed, boolean cacheHit) {
        JQuickQueryResultMeta meta = new JQuickQueryResultMeta();
        meta.setQueryId(request.getId() == null ? plan.getDataSetDefinitionId() : request.getId());
        meta.setRowCount(dataSet.firstTable().getRows().size());
        meta.setElapsedMillis(elapsed);
        meta.setCacheHit(cacheHit);
        meta.setDataSourceType(config.getType().name());
        meta.setExecuteAt(System.currentTimeMillis());
        return meta;
    }

    private static long timeoutOf(JQuickQueryRequest request, JQuickBIContext context, JQuickBILogicalQuery plan) {
        long timeout = Math.min(request.getTimeoutMillis(), context.getTimeoutMillis());
        return Math.min(timeout, plan.getTimeoutMillis());
    }

    private static long cacheTtlOf(JQuickDataSourceConfig config) {
        Object value = config.getConnectionParams().get("cacheTtlMillis");
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException ignored) {
                return DEFAULT_CACHE_TTL;
            }
        }
        return DEFAULT_CACHE_TTL;
    }

    private static JQuickBIException translate(Throwable cause) {
        if (cause instanceof JQuickBIException) {
            return (JQuickBIException) cause;
        }
        return JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "查询执行失败: " + cause.getClass().getSimpleName());
    }

    private static JQuickQueryCache defaultCache() {
        return JQuickSpiRegistry.highest(JQuickQueryCache.class).orElse(new JQuickBIInMemoryQueryCache());
    }

    private static JQuickAuditSink defaultAuditSink() {
        return JQuickSpiRegistry.highest(JQuickAuditSink.class).orElse(null);
    }
}
