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
package io.github.paohaijiao.bi.integration.app;

import io.github.paohaijiao.bi.core.auth.JQuickPermissionEffect;
import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.auth.JQuickSession;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.ops.JQuickGlobalConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuthProvider;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportSPI;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.interact.client.JQuickBIClientResource;
import io.github.paohaijiao.bi.interact.client.JQuickBIClientResources;
import io.github.paohaijiao.bi.interact.dispatch.JQuickBIInteractionDispatcher;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionCodec;
import io.github.paohaijiao.bi.query.cache.JQuickBIInMemoryQueryCache;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryExecutor;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryOutcome;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import io.github.paohaijiao.bi.query.plan.JQuickBIQueryPlanRegistry;
import io.github.paohaijiao.bi.query.registry.JQuickBIDataSourceRegistry;
import io.github.paohaijiao.bi.server.config.JQuickConfigLoader;
import io.github.paohaijiao.bi.server.config.JQuickConfigStore;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickAuditInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickAuthInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickCorsInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickCsrfInterceptor;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.routing.JQuickRouter;
import io.github.paohaijiao.bi.server.http.jdk.JQuickServer;
import io.github.paohaijiao.bi.server.http.handler.JQuickStaticResourceHandler;
import io.github.paohaijiao.bi.server.ops.JQuickBIAuditService;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.ops.JQuickBIScheduler;
import io.github.paohaijiao.bi.server.ops.JQuickBIShareTokenService;
import io.github.paohaijiao.bi.server.render.JQuickBIPageAssembler;
import io.github.paohaijiao.bi.server.render.JQuickBISensitiveMasker;
import io.github.paohaijiao.bi.server.service.JQuickCanvasService;
import io.github.paohaijiao.bi.store.auth.JQuickBIDataRule;
import io.github.paohaijiao.bi.store.auth.JQuickBIPermission;
import io.github.paohaijiao.bi.store.auth.JQuickBIRole;
import io.github.paohaijiao.bi.store.auth.JQuickBIStoreAuthProvider;
import io.github.paohaijiao.bi.store.auth.JQuickBIUser;
import io.github.paohaijiao.bi.store.storage.JQuickStorageRegistry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 十模块的装配入口。配置决定服务参数、存储后端、数据源与会话策略。
 */
public final class JQuickBIIntegrationRuntime {

    private static final String DEFAULT_USERNAME = "biuser";

    private static final String DEFAULT_CREDENTIAL = "bipass";

    private static final String DEFAULT_DB_PASSWORD = "bipass";

    private final JQuickGlobalConfig config;

    private final JQuickConfigStore configStore;

    private final JQuickServerConfig serverConfig;

    private final JQuickStorage storage;

    private final JQuickAuthProvider authProvider;

    private final JQuickBIMetrics metrics = new JQuickBIMetrics();

    private final JQuickBIAuditService auditService = new JQuickBIAuditService();

    private final JQuickBIScheduler scheduler = new JQuickBIScheduler(auditService);

    private final JQuickBIShareTokenService shareTokens = new JQuickBIShareTokenService();

    private final JQuickCanvasService canvasService;

    private final JQuickBIPageAssembler pageAssembler;

    private final JQuickBIDataSourceRegistry dataSources;

    private final JQuickBIQueryPlanRegistry plans = new JQuickBIQueryPlanRegistry();

    private final JQuickBIInMemoryQueryCache cache = new JQuickBIInMemoryQueryCache();

    private final JQuickBIQueryExecutor queryExecutor;

    private final JQuickBIInteractionDispatcher interactions = new JQuickBIInteractionDispatcher();

    private final JQuickRouter router;

    private final JQuickServer server;

    private final Map<String, JQuickBIDataSet> dataSets = new LinkedHashMap<String, JQuickBIDataSet>();

    /**
     * 用全局配置创建装配实例。
     *
     * @param config 已校验配置
     */
    public JQuickBIIntegrationRuntime(JQuickGlobalConfig config) {
        this.config = JQuickConfigLoader.validate(config);
        this.serverConfig = JQuickConfigLoader.serverConfig(this.config);
        this.configStore = new JQuickConfigStore(this.config, null);
        applyStorageProperties(this.config);
        this.storage = JQuickStorageRegistry.resolve(text(configSection("storage"), "backend", "json"));
        this.authProvider = JQuickSpiRegistry.highest(JQuickAuthProvider.class).orElseGet(() -> new JQuickBIStoreAuthProvider(storage, sessionTtlMillis()));
        this.canvasService = new JQuickCanvasService(storage);
        this.pageAssembler = new JQuickBIPageAssembler(canvasService, new JQuickBISensitiveMasker(true), serverConfig.getSourceCodeUrl(), metrics);
        this.dataSources = new JQuickBIDataSourceRegistry();
        registerDataSource();
        JQuickAuditSink auditSink = JQuickSpiRegistry.highest(JQuickAuditSink.class).orElse(null);
        this.queryExecutor = new JQuickBIQueryExecutor(dataSources, plans, cache, auditSink, 1000L);
        this.router = buildRouter();
        this.server = new JQuickServer(configStore, router, metrics);
        publishClientResources();
    }

    /**
     * 从外部配置文件创建装配实例
     */
    public static JQuickBIIntegrationRuntime load(String path) {
        return new JQuickBIIntegrationRuntime(JQuickConfigLoader.load(path));
    }

    /**
     * 安装示例用户、语义定义、查询计划与已发布画布。
     */
    public JQuickBIIntegrationRuntime installDemo() {
        installUser();
        initializeH2DemoData();
        Map<String, Object> datasource = configSection(JQuickGlobalConfig.SECTION_DATASOURCE);
        JQuickDataSourceConfig config = JQuickBIIntegrationFixtures.dataSource(datasource);
        dataSources.register(config);
        JQuickBILogicalQuery plan = JQuickBIIntegrationFixtures.queryPlan(JQuickBIIntegrationFixtures.connectorProperties(config));
        plan.setDataSourceId(config.getId());
        plans.register(plan);
        JQuickBICanvas canvas = JQuickBIIntegrationFixtures.canvas();
        canvasService.save(canvas, canvas.getVersion());
        for (io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement element : canvas.getElements()) {
            dataSets.put(element.getId(), JQuickBIIntegrationFixtures.dataSet());
        }
        return this;
    }

    /**
     * 启动服务。
     */
    public void start() {
        server.start();
    }

    /**
     * 优雅停机。
     */
    public void stop() {
        server.stop();
        scheduler.shutdown();
    }

    /**
     * 重载外部配置。运行中会先停机再启动。
     *
     * @param path 配置文件路径
     * @return 当前配置
     */
    public JQuickGlobalConfig reload(String path) {
        return server.reload(path);
    }

    public JQuickGlobalConfig config() {
        return configStore.current();
    }

    public JQuickServerConfig serverConfig() {
        return JQuickConfigLoader.serverConfig(configStore.current());
    }

    public JQuickStorage storage() {
        return storage;
    }

    public JQuickAuthProvider authProvider() {
        return authProvider;
    }

    /**
     * 返回存储层认证服务，便于访问用户仓库与会话存储。
     *
     * @return 存储层认证服务
     */
    public JQuickBIStoreAuthProvider storeAuthProvider() {
        return authStoreProvider();
    }

    public JQuickRouter router() {
        return router;
    }

    public JQuickServer server() {
        return server;
    }

    public JQuickCanvasService canvasService() {
        return canvasService;
    }

    public JQuickBIPageAssembler pageAssembler() {
        return pageAssembler;
    }

    public JQuickBIQueryExecutor queryExecutor() {
        return queryExecutor;
    }

    public JQuickBIDataSourceRegistry dataSources() {
        return dataSources;
    }

    public JQuickBIQueryPlanRegistry plans() {
        return plans;
    }

    public JQuickBIInMemoryQueryCache cache() {
        return cache;
    }

    public JQuickBIInteractionDispatcher interactions() {
        return interactions;
    }

    public JQuickBIAuditService auditService() {
        return auditService;
    }

    public JQuickBIScheduler scheduler() {
        return scheduler;
    }

    public JQuickBIShareTokenService shareTokens() {
        return shareTokens;
    }

    public JQuickBIMetrics metrics() {
        return metrics;
    }

    public Map<String, JQuickBIDataSet> dataSets() {
        return Collections.unmodifiableMap(dataSets);
    }

    /**
     * 生成一个带权限和画布的 BI 上下文
     */
    public JQuickBIContext context(JQuickPrincipal principal, String tenantId, JQuickBICanvas canvas) {
        JQuickBIContext context = JQuickBIContext.builder()
                .tenantId(tenantId)
                .userId(principal == null ? null : principal.getId())
                .userName(principal == null ? null : principal.getName())
                .principal(principal)
                .timeoutMillis(30000L)
                .build();
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("bi.dataPermission", JQuickBIIntegrationFixtures.dataPermission(principal, tenantId));
        if (canvas != null) {
            attributes.put("canvas", canvas);
        }
        context.setAttributes(attributes);
        return context.withVariable("biPassword", DEFAULT_DB_PASSWORD);
    }

    /**
     * 执行语义到查询的完整链路
     */
    public JQuickBIQueryOutcome query(JQuickPrincipal principal, String tenantId) {
        JQuickBIContext context = context(principal, tenantId, null);
        io.github.paohaijiao.bi.core.query.JQuickQueryRequest request =
                io.github.paohaijiao.bi.core.query.JQuickQueryRequest.builder()
                        .id("sales-query")
                        .dataSetDefinitionId(JQuickBIIntegrationFixtures.DATA_SET_DEFINITION_ID)
                        .dimension("region")
                        .metric("amount")
                        .build();
        return queryExecutor.executeOutcome(request, context, null);
    }

    /**
     * 分发交互协议；编辑命令执行后写回画布
     */
    public JQuickInteractionResult dispatch(JQuickInteraction interaction, JQuickBIContext context) {
        JQuickBICanvas canvas = null;
        if (interaction.getSourceCanvasId() != null) {
            canvas = canvasService.load(interaction.getSourceCanvasId());
        } else if (interaction.getEditCommand() != null) {
            Object candidate = context.getAttribute("canvas");
            if (candidate instanceof JQuickBICanvas) {
                canvas = (JQuickBICanvas) candidate;
            }
        }
        Map<String, Object> attributes = new LinkedHashMap<String, Object>(context.getAttributes());
        attributes.put("bi.dataPermission", JQuickBIIntegrationFixtures.dataPermission(context.getPrincipal(), context.getTenantId()));
        if (canvas != null) {
            attributes.put("canvas", canvas);
        }
        context.setAttributes(attributes);
        JQuickInteractionResult result = interactions.dispatch(interaction, context);
        if (canvas != null && interaction.getEditCommand() != null) {
            canvasService.save(canvas, canvas.getVersion());
        }
        auditService.record("INTERACTION", interaction.getTargetId(), result.getStatus().name(), context, JQuickBIInteractionCodec.toAuditMap(interaction));
        return result;
    }

    private void installUser() {
        JQuickBIRole role = new JQuickBIRole("viewer", "查看者")
                .permission(new JQuickBIPermission("p-view", "*", "view", JQuickPermissionEffect.ALLOW))
                .permission(new JQuickBIPermission("p-edit", "*", "edit", JQuickPermissionEffect.ALLOW))
                .permission(new JQuickBIPermission("p-read", "*", "read", JQuickPermissionEffect.ALLOW))
                .dataRule(new JQuickBIDataRule(JQuickBIIntegrationFixtures.DATA_SET_DEFINITION_ID)
                        .equal("region", "EAST")
                        .mask("amount"));
        JQuickBIStoreAuthProvider provider = authStoreProvider();
        provider.getRepository().saveRole(role);
        JQuickBIUser user = new JQuickBIUser(DEFAULT_USERNAME, "集成示例用户", DEFAULT_CREDENTIAL);
        user.setRoleItems(Collections.singletonList(role));
        provider.getRepository().saveUser(user);
    }

    private JQuickBIStoreAuthProvider authStoreProvider() {
        if (authProvider instanceof JQuickBIStoreAuthProvider) {
            return (JQuickBIStoreAuthProvider) authProvider;
        }
        return new JQuickBIStoreAuthProvider(storage, sessionTtlMillis());
    }

    private void registerDataSource() {
        Map<String, Object> section = configSection(JQuickGlobalConfig.SECTION_DATASOURCE);
        if (section == null || section.isEmpty()) {
            return;
        }
        dataSources.register(JQuickBIIntegrationFixtures.dataSource(section));
    }

    private void initializeH2DemoData() {
        Map<String, Object> section = configSection(JQuickGlobalConfig.SECTION_DATASOURCE);
        if (!"H2".equalsIgnoreCase(text(section, "subType", "H2"))) {
            return;
        }
        String url = text(section, "url", "jdbc:h2:mem:jquick_bi_example;DB_CLOSE_DELAY=-1");
        String username = text(section, "username", DEFAULT_USERNAME);
        try (Connection connection = DriverManager.getConnection(url, username, DEFAULT_DB_PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS SALES (REGION VARCHAR(32), AMOUNT DECIMAL(12,2))");
            statement.execute("DELETE FROM SALES");
            statement.execute("INSERT INTO SALES (REGION, AMOUNT) VALUES ('EAST', 12.50), ('WEST', 8.00)");
        } catch (Exception ignored) {
            // H2 示例数据不可用时仍允许装配，查询链路会给出明确失败原因。
        }
    }

    private JQuickRouter buildRouter() {
        JQuickRouter result = new JQuickRouter(serverConfig, new io.github.paohaijiao.bi.server.http.session.JQuickSessionManager(serverConfig.getSessionTimeoutSeconds()));
        result.addInterceptor(new JQuickCorsInterceptor());
        result.addInterceptor(new JQuickCsrfInterceptor("/login", "/share/issue", "/share/revoke", "/scheduler/trigger"));
        result.addInterceptor(new JQuickAuthInterceptor(serverConfig.getStaticMapping()));
        result.addInterceptor(new JQuickAuditInterceptor(auditService));
        JQuickOps ops = new JQuickOps();
        result.register("GET", "/health", ops);
        result.register("GET", "/metrics", ops);
        result.register("GET", "/audit", ops);
        result.register("POST", "/scheduler/trigger", ops);
        result.register("POST", "/share/issue", ops);
        result.register("GET", "/share/verify", ops);
        result.register("POST", "/share/revoke", ops);
        result.register("GET", "/login", new JQuickLogin());
        result.register("POST", "/login", new JQuickLogin());
        result.register("GET", "/canvas/*", new JQuickDashboard());
        result.register("POST", "/canvas/*", new JQuickDashboard());
        result.register("POST", "/interaction", new JQuickInteractionEndpoint());
        result.register("GET", "/export", new JQuickExport());
        result.register("GET", serverConfig.getStaticMapping() + "/*", new JQuickStaticResourceHandler(serverConfig));
        return result;
    }

    private void publishClientResources() {
        Path root = Paths.get(serverConfig.getStaticDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
            writeResource(root, "jquick-interact.js", JQuickBIClientResources.script().getBytes(StandardCharsets.UTF_8));
            writeResource(root, "jquick-designer.js", io.github.paohaijiao.bi.designer.client
                    .JQuickBIDesignerResources.script().getBytes(StandardCharsets.UTF_8));
        } catch (IOException failure) {
            throw new IllegalStateException("静态资源发布失败: " + root, failure);
        }
    }

    private static void writeResource(Path root, String fileName, byte[] content)
            throws IOException {
        Files.write(root.resolve(fileName), content);
    }

    private Map<String, Object> configSection(String name) {
        return configStore.current().getSection(name);
    }

    private static String text(Map<String, Object> section, String key, String fallback) {
        Object value = section == null ? null : section.get(key);
        return value == null || String.valueOf(value).trim().isEmpty() ? fallback : String.valueOf(value).trim();
    }

    private static boolean bool(Map<String, Object> section, String key, boolean fallback) {
        Object value = section == null ? null : section.get(key);
        return value == null ? fallback : Boolean.parseBoolean(String.valueOf(value));
    }

    private static long longValue(Map<String, Object> section, String key, long fallback) {
        Object value = section == null ? null : section.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value == null) {
            return fallback;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private long sessionTtlMillis() {
        Map<String, Object> section = configSection(JQuickGlobalConfig.SECTION_STORAGE);
        return longValue(section, "sessionTtlMillis", 7200000L);
    }

    private static void applyStorageProperties(JQuickGlobalConfig config) {
        Map<String, Object> section = config.getSection(JQuickGlobalConfig.SECTION_STORAGE);
        set("jquick.bi.storage.backend", text(section, "backend", "json"));
        set("jquick.bi.store.json.dir", text(section, "jsonDir", "target/jquick-bi-store/json"));
        set("jquick.bi.store.xml.dir", text(section, "xmlDir", "target/jquick-bi-store/xml"));
        set("jquick.bi.store.jdbc.url", text(section, "jdbcUrl", "jdbc:h2:mem:jquick_bi_store;DB_CLOSE_DELAY=-1"));
        set("jquick.bi.store.jdbc.user", text(section, "jdbcUser", "sa"));
        set("jquick.bi.store.jdbc.password", text(section, "jdbcPassword", ""));
        set("jquick.bi.auth.session.ttlMillis", String.valueOf(longValue(section, "sessionTtlMillis", 7200000L)));
        JQuickSpiRegistry.reload(JQuickStorage.class);
        JQuickSpiRegistry.reload(JQuickAuthProvider.class);
        JQuickSpiRegistry.reload(JQuickAuditSink.class);
    }

    private static void set(String key, String value) {
        if (value != null && !value.trim().isEmpty() || key.endsWith("password")) {
            System.setProperty(key, value == null ? "" : value);
        }
    }

    private static String canvasId(String path, String suffix) {
        String value = path == null ? "" : path;
        if (value.startsWith("/")) {
            value = value.substring(1);
        }
        if (suffix != null && !suffix.isEmpty() && value.endsWith(suffix)) {
            value = value.substring(0, value.length() - suffix.length());
        }
        int slash = value.indexOf('/');
        return slash < 0 ? value : value.substring(slash + 1);
    }

    private final class JQuickOps implements io.github.paohaijiao.bi.server.http.JQuickHttpHandler {
        private final io.github.paohaijiao.bi.server.http.handler.JQuickOpsHandler delegate =
                new io.github.paohaijiao.bi.server.http.handler.JQuickOpsHandler(
                        metrics, auditService, scheduler, shareTokens);

        @Override
        public JQuickHttpResponse handle(JQuickHttpRequest request) {
            return delegate.handle(request);
        }
    }

    private final class JQuickLogin implements io.github.paohaijiao.bi.server.http.JQuickHttpHandler {
        @Override
        public JQuickHttpResponse handle(JQuickHttpRequest request) {
            String username = request.param("username");
            String credential = request.param("credential");
            if ("POST".equalsIgnoreCase(request.getMethod()) && request.getBody().length > 0) {
                String json = new String(request.getBody(), StandardCharsets.UTF_8);
                JQuickBIIntegrationFixtures.LoginRequest body = JQuickJsonUtils.fromJson(json, JQuickBIIntegrationFixtures.LoginRequest.class);
                if (body != null) {
                    username = body.getUsername();
                    credential = body.getCredential();
                }
            }
            JQuickBIContext context = request.getBiContext() == null ? JQuickBIContext.builder().build() : request.getBiContext();
            JQuickSession authSession = authProvider.login(username, credential, context);
            JQuickBISessionHolder holder = new JQuickBISessionHolder(authSession);
            io.github.paohaijiao.bi.server.http.session.JQuickBISession session = router.getSessionManager().authenticate(request.getSessionId(), holder.principal());
            Map<String, Object> data = new LinkedHashMap<String, Object>();
            data.put("sessionId", session.getId());
            data.put("csrfToken", session.getCsrfToken());
            auditService.record("LOGIN", username, "SUCCESS", context, Collections.<String, Object>emptyMap());
            return JQuickHttpResponse.json(200, data)
                    .header("Set-Cookie", serverConfig.getSessionCookieName() + "=" + session.getId() + "; Path=" + serverConfig.getContextPath() + "; HttpOnly; SameSite=Lax");
        }
    }

    private final class JQuickDashboard implements io.github.paohaijiao.bi.server.http.JQuickHttpHandler {
        @Override
        public JQuickHttpResponse handle(JQuickHttpRequest request) {
            String path = request.getPath();
            if ("POST".equalsIgnoreCase(request.getMethod()) && path.endsWith("/save")) {
                return new JQuickCanvasSave().handle(request);
            }
            String canvasId = canvasId(path, "");
            long version = canvasService.load(canvasId).getVersion();
            String requested = request.param("version");
            if (requested != null && !requested.trim().isEmpty()) {
                version = Long.parseLong(requested);
            }
            JQuickBIContext context = request.getBiContext();
            Map<String, Object> attributes = new LinkedHashMap<String, Object>(context.getAttributes());
            attributes.put("bi.dataPermission", JQuickBIIntegrationFixtures.dataPermission(context.getPrincipal(), context.getTenantId()));
            context.setAttributes(attributes);
            return pageAssembler.assemble(canvasId, version, context, dataSets);
        }
    }

    private final class JQuickCanvasSave implements io.github.paohaijiao.bi.server.http.JQuickHttpHandler {
        @Override
        public JQuickHttpResponse handle(JQuickHttpRequest request) {
            String canvasId = canvasId(request.getPath(), "/save");
            String json = new String(request.getBody(), StandardCharsets.UTF_8);
            io.github.paohaijiao.bi.data.document.JQuickBICanvasDocument document = JQuickJsonUtils.fromJson(json, io.github.paohaijiao.bi.data.document.JQuickBICanvasDocument.class);
            JQuickBICanvas canvas = io.github.paohaijiao.bi.data.canvas.JQuickBICanvas.fromDocument(document);
            if (!canvasId.equals(canvas.getId())) {
                throw io.github.paohaijiao.bi.core.exception.JQuickBIException.of(io.github.paohaijiao.bi.core.exception.JQuickErrorCode.PARAM_INVALID, "画布标识与文档不一致");
            }
            canvasService.save(canvas, canvas.getVersion());
            Map<String, Object> result = new LinkedHashMap<String, Object>();
            result.put("canvasId", canvasId);
            result.put("version", canvas.getVersion());
            return JQuickHttpResponse.json(200, result);
        }
    }

    private final class JQuickInteractionEndpoint implements io.github.paohaijiao.bi.server.http.JQuickHttpHandler {
        @Override
        public JQuickHttpResponse handle(JQuickHttpRequest request) {
            String json = new String(request.getBody(), StandardCharsets.UTF_8);
            JQuickBIContext context = request.getBiContext();
            JQuickInteraction interaction = JQuickBIInteractionCodec.deserialize(json, context);
            JQuickInteractionResult result = dispatch(interaction, context);
            return JQuickHttpResponse.json(200, result);
        }
    }

    private final class JQuickExport implements io.github.paohaijiao.bi.server.http.JQuickHttpHandler {
        @Override
        public JQuickHttpResponse handle(JQuickHttpRequest request) {
            String format = request.param("format") == null ? "PDF" : request.param("format");
            JQuickExportSPI exporter = JQuickSpiRegistry.highest(JQuickExportSPI.class).orElse(null);
            if (exporter == null) {
                throw io.github.paohaijiao.bi.core.exception.JQuickBIException.of(io.github.paohaijiao.bi.core.exception.JQuickErrorCode.CONFIG_INVALID, "未注册导出实现");
            }
            io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest exportRequest = new io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest();
            exportRequest.setFormat(format.toUpperCase(Locale.ROOT));
            exportRequest.setChart(JQuickBIIntegrationFixtures.chart());
            exportRequest.setDataSet(JQuickBIIntegrationFixtures.dataSet());
            exportRequest.setCanvasId(JQuickBIIntegrationFixtures.CANVAS_ID);
            exportRequest.setContext(request.getBiContext());
            io.github.paohaijiao.bi.core.spi.render.JQuickExportResult result = exporter.export(exportRequest);
            JQuickHttpResponse response = new JQuickHttpResponse();
            response.header("Content-Type", result.getContentType());
            response.header("Content-Disposition", "attachment; filename=" + result.getFileName());
            response.setBody(result.getContent());
            return response;
        }
    }

    private static final class JQuickBISessionHolder {

        private final JQuickSession session;

        private JQuickBISessionHolder(JQuickSession session) {
            this.session = session;
        }

        private JQuickPrincipal principal() {
            return session.getPrincipal();
        }
    }
}
