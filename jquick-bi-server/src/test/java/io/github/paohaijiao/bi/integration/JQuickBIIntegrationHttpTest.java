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

import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.integration.app.JQuickBIIntegrationRuntime;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import lombok.Data;
/**
 * 按 contextPath 通过 HTTP 访问登录、页面、静态资源与健康检查。
 */
class JQuickBIIntegrationHttpTest {

    @Test
    void browserCanOpenPublishedDashboardUnderContextPath() throws Exception {
        int port = JQuickBIIntegrationTestSupport.freePort();
        String root = "target/jquick-bi-integration/http";
        JQuickBIIntegrationRuntime runtime = new JQuickBIIntegrationRuntime(
                JQuickBIIntegrationTestSupport.config("http", "json", port, "/bi",
                        root + "/static", root + "/json", root + "/xml",
                        "jdbc:h2:mem:http;DB_CLOSE_DELAY=-1"));
        runtime.installDemo();
        runtime.start();
        String base = "http://127.0.0.1:" + port + "/bi";
        try {
            String loginBody = get(base + "/login?username=biuser&credential=bipass", null).body;
            LoginResponse login = JQuickJsonUtils.fromJson(loginBody, LoginResponse.class);
            assertNotNull(login);
            assertNotNull(login.getSessionId());
            String cookie = "JQUICK_BI_SESSION=" + login.getSessionId();

            Response health = get(base + "/health", cookie);
            assertEquals(200, health.status);

            Response dashboard = get(base + "/canvas/sales-dashboard", cookie);
            assertEquals(200, dashboard.status, dashboard.body);
            assertFalse(dashboard.body.trim().isEmpty());
            assertTrue(dashboard.body.contains("https://github.com/paohaijiao/jquick-bi"));
            assertTrue(dashboard.body.contains("EAST"));

            Response script = get(base + "/static/jquick-designer.js", null);
            assertEquals(200, script.status);
            assertTrue(script.body.contains("jquick"));

            Response wrongContext = get("http://127.0.0.1:" + port + "/other/health", null);
            assertEquals(404, wrongContext.status);
        } finally {
            runtime.stop();
        }
    }

    private static Response get(String url, String cookie) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        if (cookie != null) {
            connection.setRequestProperty("Cookie", cookie);
        }
        try {
            int status = connection.getResponseCode();
            InputStream stream = status < 400 ? connection.getInputStream() : connection.getErrorStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (stream != null) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = stream.read(buffer)) >= 0) {
                    out.write(buffer, 0, count);
                }
                stream.close();
            }
            return new Response(status, new String(out.toByteArray(), StandardCharsets.UTF_8));
        } finally {
            connection.disconnect();
        }
    }

    private static final class Response {
        private final int status;
        private final String body;

        private Response(int status, String body) {
            this.status = status;
            this.body = body;
        }
    }

    /**
     * 登录响应。
     */
    @Data
    public static final class LoginResponse {
        private String sessionId;
        private String csrfToken;

    }
}
