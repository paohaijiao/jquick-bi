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

import io.github.paohaijiao.bi.core.ops.JQuickGlobalConfig;
import io.github.paohaijiao.bi.server.config.JQuickConfigLoader;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 集成测试配置工具。
 */
final class JQuickBIIntegrationTestSupport {

    private JQuickBIIntegrationTestSupport() {
    }

    static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException failure) {
            throw new IllegalStateException("无法分配测试端口", failure);
        }
    }

    static JQuickGlobalConfig config(String name, String backend, int port,
                                     String contextPath, String staticDir,
                                     String jsonDir, String xmlDir, String jdbcUrl) {
        String suffix = name.replaceAll("[^A-Za-z0-9_-]", "_");
        String content = "server.host=127.0.0.1\n"
                + "server.port=" + port + "\n"
                + "server.contextPath=" + contextPath + "\n"
                + "server.corePoolSize=2\n"
                + "server.maxPoolSize=4\n"
                + "server.workQueueCapacity=64\n"
                + "server.staticDir=" + staticDir + "\n"
                + "server.staticMapping=/static\n"
                + "server.welcomePage=/canvas/sales-dashboard\n"
                + "server.sourceCodeUrl=https://github.com/paohaijiao/jquick-bi\n"
                + "storage.backend=" + backend + "\n"
                + "storage.jsonDir=" + jsonDir + "\n"
                + "storage.xmlDir=" + xmlDir + "\n"
                + "storage.jdbcUrl=" + jdbcUrl + "\n"
                + "storage.jdbcUser=sa\n"
                + "storage.jdbcPassword=\n"
                + "storage.sessionTtlMillis=7200000\n"
                + "datasource.id=h2-sales-" + suffix + "\n"
                + "datasource.type=DATABASE\n"
                + "datasource.subType=H2\n"
                + "datasource.driver=org.h2.Driver\n"
                + "datasource.url=jdbc:h2:mem:" + suffix + ";DB_CLOSE_DELAY=-1\n"
                + "datasource.username=biuser\n"
                + "datasource.password={biPassword}\n"
                + "datasource.sql=SELECT REGION, AMOUNT FROM SALES\n"
                + "datasource.cacheEnabled=true\n"
                + "datasource.cacheTtlMillis=60000\n"
                + "i18n.defaultLocale=zh_CN\n";
        return JQuickConfigLoader.fromProperties(content);
    }

    static Path writeConfig(String name, JQuickGlobalConfig config) throws IOException {
        StringBuilder text = new StringBuilder();
        for (java.util.Map.Entry<String, java.util.Map<String, Object>> section
                : config.getSections().entrySet()) {
            for (java.util.Map.Entry<String, Object> entry : section.getValue().entrySet()) {
                text.append(section.getKey()).append('.').append(entry.getKey())
                        .append('=').append(entry.getValue()).append('\n');
            }
        }
        Path target = Paths.get("target", "jquick-bi-integration", name + ".properties");
        Files.createDirectories(target.getParent());
        Files.write(target, text.toString().getBytes(StandardCharsets.UTF_8));
        return target;
    }
}
