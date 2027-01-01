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
package io.github.paohaijiao.bi.integration;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionResult;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionStatus;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.core.spi.render.JQuickExportSPI;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;
import io.github.paohaijiao.bi.integration.app.JQuickBIIntegrationFixtures;
import io.github.paohaijiao.bi.integration.app.JQuickBIIntegrationRuntime;
import io.github.paohaijiao.bi.interact.protocol.JQuickBIInteractionFactory;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryOutcome;
import io.github.paohaijiao.bi.server.config.JQuickConfigLoader;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.store.auth.JQuickBIUser;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 十模块端到端装配验证。
 */
class JQuickBIIntegrationChainTest {

    @Test
    void semanticQueryCanvasRenderInteractionEditAndExportWorkTogether() {
        JQuickBIIntegrationRuntime runtime = runtime("chain", "json").installDemo();
        try {
            JQuickBIUser user = runtime.storeAuthProvider().getRepository()
                    .findUser("biuser");
            assertNotNull(user);
            JQuickBIContext context = runtime.context(user, "t-east", null);

            assertNotNull(JQuickBIIntegrationFixtures.semanticQuery().getDimensions());
            assertFalse(JQuickBIIntegrationFixtures.semanticQuery().getMetrics().isEmpty());

            JQuickBIQueryOutcome first = runtime.query(user, "t-east");
            JQuickBIQueryOutcome cached = runtime.query(user, "t-east");
            JQuickBIQueryOutcome otherTenant = runtime.query(user, "t-west");
            assertEquals(1, first.getDataSet().firstTable().getRows().size());
            assertEquals("EAST", first.getDataSet().firstTable().getRows().get(0).get("region"));
            assertFalse(first.getMeta().isCacheHit());
            assertTrue(cached.getMeta().isCacheHit());
            assertFalse(otherTenant.getMeta().isCacheHit());
            assertEquals("WEST", otherTenant.getDataSet().firstTable().getRows().get(0).get("region"));

            JQuickBIException denied = assertThrows(JQuickBIException.class, () -> {
                JQuickQueryRequest request = JQuickQueryRequest.builder()
                        .id("sales-query")
                        .dataSetDefinitionId(JQuickBIIntegrationFixtures.DATA_SET_DEFINITION_ID)
                        .build();
                runtime.queryExecutor().execute(request, JQuickBIContext.builder().build());
            });
            assertEquals(JQuickErrorCode.QUERY_PERMISSION_DENIED, denied.getErrorCode());

            JQuickBICanvas canvas = runtime.canvasService()
                    .load(JQuickBIIntegrationFixtures.CANVAS_ID);
            JQuickHttpResponse page = runtime.pageAssembler().assemble(
                    canvas.getId(), canvas.getVersion(), context, runtime.dataSets());
            assertEquals(200, page.getStatus());
            String html = page.bodyAsString();
            assertTrue(html.contains("jquick-bi"));
            assertTrue(html.contains("EAST"));

            Map<String, Object> filterParams = new LinkedHashMap<String, Object>();
            filterParams.put("field", "amount");
            filterParams.put("value", 10);
            JQuickInteraction filter = JQuickBIInteractionFactory.create(
                    JQuickInteractionType.FILTER, "table-1", context, filterParams);
            JQuickInteractionResult filterResult = runtime.dispatch(filter, context);
            assertEquals(JQuickInteractionStatus.SUCCESS, filterResult.getStatus());

            JQuickBICanvas before = runtime.canvasService().load(canvas.getId());
            JQuickBICanvasElement element = before.getElement("chart-1");
            int originalX = element.getX();
            long originalVersion = before.getVersion();
            Map<String, Object> beforeSpec = JQuickBIEditCommandFactory.spec(element);
            JQuickBICanvasElement moved = element.copy("chart-1");
            moved.setX(originalX + 20);
            Map<String, Object> afterSpec = JQuickBIEditCommandFactory.spec(moved);
            io.github.paohaijiao.bi.core.interact.JQuickEditCommand command =
                    JQuickBIEditCommandFactory.create(before.getId(), "chart-1",
                            io.github.paohaijiao.bi.core.interact.JQuickEditCommandType.MOVE,
                            beforeSpec, afterSpec, "biuser", before.getVersion());
            JQuickBIContext editContext = runtime.context(user, "t-east", before);
            JQuickInteraction edit = JQuickBIInteractionFactory.edit("chart-1", command, editContext);
            JQuickInteractionResult editResult = runtime.dispatch(edit, editContext);
            assertEquals(JQuickInteractionStatus.SUCCESS, editResult.getStatus());
            JQuickBICanvas after = runtime.canvasService().load(canvas.getId());
            assertTrue(after.getElement("chart-1").getX() > originalX);
            assertTrue(after.getVersion() > originalVersion);

            JQuickExportSPI exporter = JQuickSpiRegistry.highest(JQuickExportSPI.class).orElse(null);
            assertNotNull(exporter);
            io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest exportRequest =
                    new io.github.paohaijiao.bi.core.spi.render.JQuickExportRequest();
            exportRequest.setFormat("XLSX");
            exportRequest.setChart(JQuickBIIntegrationFixtures.chart());
            exportRequest.setDataSet(JQuickBIIntegrationFixtures.dataSet());
            exportRequest.setContext(context);
            assertTrue(exporter.export(exportRequest).getSize() > 0);

            String token = runtime.shareTokens()
                    .issue(canvas.getId(), "biuser", 60).getToken();
            assertEquals(canvas.getId(), runtime.shareTokens().verify(token));
            runtime.shareTokens().revoke(token);
            assertThrows(JQuickBIException.class, () -> runtime.shareTokens().verify(token));
        } finally {
            runtime.stop();
        }
    }

    @Test
    void configReloadChangesPortContextPathAndGracefullyStops() throws Exception {
        int firstPort = JQuickBIIntegrationTestSupport.freePort();
        int secondPort = JQuickBIIntegrationTestSupport.freePort();
        JQuickBIIntegrationRuntime runtime = runtime("reload", "json", firstPort, "/bi");
        try {
            runtime.installDemo();
            runtime.start();
            assertTrue(runtime.server().isRunning());
            assertEquals(firstPort, runtime.server().getPort());
            assertEquals("/bi", runtime.serverConfig().getContextPath());

            JQuickHttpRequest wrongContext = request("/other/health", "GET");
            assertEquals(400, runtime.router().route(wrongContext).getStatus());

            java.nio.file.Path second = JQuickBIIntegrationTestSupport.writeConfig("reload-second",
                    JQuickBIIntegrationTestSupport.config("reloadsecond", "json", secondPort,
                            "/bi-second", "target/jquick-bi-integration/static-second",
                            "target/jquick-bi-integration/store/json-second",
                            "target/jquick-bi-integration/store/xml-second",
                            "jdbc:h2:mem:reloadsecond;DB_CLOSE_DELAY=-1"));
            runtime.reload(second.toAbsolutePath().toString());
            assertTrue(runtime.server().isRunning());
            assertEquals(secondPort, runtime.server().getPort());
            assertEquals("/bi-second", runtime.serverConfig().getContextPath());
            assertEquals(2, runtime.serverConfig().getCorePoolSize());
        } finally {
            runtime.stop();
        }
        assertFalse(runtime.server().isRunning());
    }

    @Test
    void storageMigrationRestoresCanvasBetweenBackends() {
        JQuickBIIntegrationRuntime source = runtime("migrate-json", "json").installDemo();
        String backup = source.storage().backup();
        source.stop();

        JQuickBIIntegrationRuntime target = runtime("migrate-xml", "xml");
        target.storage().restore(backup);
        JQuickBICanvas restored = target.canvasService()
                .load(JQuickBIIntegrationFixtures.CANVAS_ID);
        assertEquals(3, restored.getElements().size());
        target.stop();
    }

    @Test
    void invalidConfigurationFailsFast() {
        String invalid = "server.port=70000\nserver.contextPath=/bi\n";
        assertThrows(JQuickBIException.class,
                () -> JQuickConfigLoader.validate(JQuickConfigLoader.fromProperties(invalid)));
    }

    private static JQuickBIIntegrationRuntime runtime(String name, String backend) {
        return runtime(name, backend, JQuickBIIntegrationTestSupport.freePort(), "/bi");
    }

    private static JQuickBIIntegrationRuntime runtime(String name, String backend,
                                                      int port, String contextPath) {
        String root = "target/jquick-bi-integration/" + name;
        return new JQuickBIIntegrationRuntime(JQuickBIIntegrationTestSupport.config(
                name, backend, port, contextPath,
                Paths.get(root, "static").toString(),
                Paths.get(root, "json").toString(),
                Paths.get(root, "xml").toString(),
                "jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1"));
    }

    private static JQuickHttpRequest request(String uri, String method) {
        JQuickHttpRequest request = new JQuickHttpRequest();
        request.setUri(uri);
        request.setPath(uri);
        request.setMethod(method);
        return request;
    }
}
