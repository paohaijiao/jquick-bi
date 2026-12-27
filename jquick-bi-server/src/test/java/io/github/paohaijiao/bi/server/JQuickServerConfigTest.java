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
package io.github.paohaijiao.bi.server;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.ops.JQuickGlobalConfig;
import io.github.paohaijiao.bi.server.config.JQuickConfigLoader;
import io.github.paohaijiao.bi.server.config.JQuickConfigStore;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JQuickServerConfigTest {

    @Test
    void loadsPropertiesAndJsonConfiguration() {
        String properties = "server.port=18081\n"
                + "server.contextPath=bi2\n"
                + "server.corePoolSize=2\n"
                + "server.maxPoolSize=4\n"
                + "server.sourceCodeUrl=https://example.test/props\n";
        JQuickGlobalConfig fromProperties = JQuickConfigLoader.fromProperties(properties);
        JQuickServerConfig server = JQuickConfigLoader.serverConfig(fromProperties);
        assertEquals(18081, server.getPort());
        assertEquals("/bi2", server.getContextPath());
        assertEquals(2, server.getCorePoolSize());
        assertEquals(4, server.getMaxPoolSize());
        assertEquals("https://example.test/props", server.getSourceCodeUrl());

        String json = "{\"sections\":{\"server\":{\"port\":18082,"
                + "\"contextPath\":\"/bi3\",\"sourceCodeUrl\":\"https://example.test/json\"}}}";
        JQuickGlobalConfig fromJson = JQuickConfigLoader.fromJson(json);
        JQuickServerConfig jsonServer = JQuickConfigLoader.serverConfig(fromJson);
        assertEquals(18082, jsonServer.getPort());
        assertEquals("/bi3", jsonServer.getContextPath());
        assertEquals("https://example.test/json", jsonServer.getSourceCodeUrl());
    }

    @Test
    void invalidConfigurationFailsFast() {
        assertThrows(JQuickBIException.class, () -> JQuickServerConfig.fromMap(
                JQuickBITestSupport.map("port", 70000)));
        assertThrows(JQuickBIException.class, () -> JQuickServerConfig.fromMap(
                JQuickBITestSupport.map("contextPath", "../bi")));
        assertThrows(JQuickBIException.class, () -> JQuickServerConfig.fromMap(
                JQuickBITestSupport.map("corePoolSize", -1)));
        assertThrows(JQuickBIException.class, () -> JQuickServerConfig.fromMap(
                JQuickBITestSupport.map("corePoolSize", 8, "maxPoolSize", 4)));
        assertThrows(JQuickBIException.class, () -> JQuickServerConfig.fromMap(
                JQuickBITestSupport.map("sourceCodeUrl", "")));
    }

    @Test
    void failedReloadKeepsPreviousConfiguration(@TempDir Path directory) throws Exception {
        Path good = directory.resolve("good.properties");
        Path bad = directory.resolve("bad.properties");
        Files.write(good, "server.port=18083\n".getBytes(StandardCharsets.UTF_8));
        Files.write(bad, "server.port=70000\n".getBytes(StandardCharsets.UTF_8));

        JQuickGlobalConfig initial = JQuickConfigLoader.fromProperties("server.port=18080\n");
        JQuickConfigStore store = new JQuickConfigStore(initial, good.toString());
        store.reload(good.toString());
        assertEquals(18083, JQuickConfigLoader.serverConfig(store.current()).getPort());

        assertThrows(JQuickBIException.class, () -> store.reload(bad.toString()));
        assertEquals(18083, JQuickConfigLoader.serverConfig(store.current()).getPort());
        assertTrue(good.toString().equals(store.sourcePath()));
    }
}
