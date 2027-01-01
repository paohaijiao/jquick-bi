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
package io.github.paohaijiao.bi.server.http.jdk;

import com.sun.net.httpserver.HttpServer;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickGlobalConfig;
import io.github.paohaijiao.bi.server.config.JQuickConfigLoader;
import io.github.paohaijiao.bi.server.config.JQuickConfigStore;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.routing.JQuickRouter;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JDK HttpServer 门面。负责生命周期、线程池与项目路径挂载。
 */
public class JQuickServer {

    private final JQuickConfigStore configStore;

    private final JQuickRouter router;

    private final JQuickBIMetrics metrics;

    private volatile HttpServer server;

    private volatile ExecutorService executor;

    private volatile boolean running;

    public JQuickServer(JQuickConfigStore configStore, JQuickRouter router, JQuickBIMetrics metrics) {
        if (configStore == null || router == null || metrics == null) {
            throw new IllegalArgumentException("配置、路由与指标不能为 null");
        }
        this.configStore = configStore;
        this.router = router;
        this.metrics = metrics;
    }

    private static ExecutorService executor(JQuickServerConfig config) {
        AtomicInteger sequence = new AtomicInteger();
        ThreadFactory factory = runnable -> {
            Thread thread = new Thread(runnable, config.getThreadNamePrefix() + sequence.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
        return new ThreadPoolExecutor(config.getCorePoolSize(), config.getMaxPoolSize(), config.getKeepAliveSeconds(), TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(config.getWorkQueueCapacity()), factory, new ThreadPoolExecutor.CallerRunsPolicy());
    }

    /**
     * 启动服务。重复启动会被拒绝。
     */
    public synchronized void start() {
        if (running) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "服务已在运行");
        }
        JQuickServerConfig config = JQuickConfigLoader.serverConfig(configStore.current());
        try {
            HttpServer httpServer = HttpServer.create(new InetSocketAddress(config.getHost(), config.getPort()), config.getBacklog());
            JQuickJdkHttpHandler handler = new JQuickJdkHttpHandler(configStore, router, metrics);
            String context = config.getContextPath();
            httpServer.createContext(context, handler);
            if (!"/".equals(context)) {
                httpServer.createContext(context + "/", handler);
            }
            ExecutorService pool = executor(config);
            httpServer.setExecutor(pool);
            httpServer.start();
            this.executor = pool;
            this.server = httpServer;
            this.running = true;
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "服务启动失败: " + failure.getMessage());
        }
    }

    /**
     * 优雅停机并释放线程池。
     */
    public synchronized void stop() {
        if (server == null) {
            running = false;
            return;
        }
        server.stop(0);
        server = null;
        if (executor != null) {
            executor.shutdown();
            try {
                executor.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
        running = false;
    }

    /**
     * 重新加载配置。运行中会先停机再按新配置启动。
     *
     * @param path 配置文件路径
     * @return 生效的全局配置
     */
    public synchronized JQuickGlobalConfig reload(String path) {
        configStore.reload(path);
        if (running) {
            stop();
            start();
        }
        return configStore.current();
    }

    public boolean isRunning() {
        return running;
    }

    /**
     * 返回实际监听端口，未启动时返回配置端口。
     *
     * @return 端口号
     */
    public int getPort() {
        if (server != null) {
            return server.getAddress().getPort();
        }
        return JQuickConfigLoader.serverConfig(configStore.current()).getPort();
    }
}
