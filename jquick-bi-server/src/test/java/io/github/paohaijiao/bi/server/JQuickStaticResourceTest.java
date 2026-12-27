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

import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.handler.JQuickStaticResourceHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JQuickStaticResourceTest {

    @Test
    void servesMappedResourceAndBlocksTraversal(@TempDir Path directory) throws Exception {
        Files.write(directory.resolve("app.css"), "body{color:red}".getBytes(StandardCharsets.UTF_8));
        JQuickServerConfig config = JQuickServerConfig.fromMap(JQuickBITestSupport.map(
                "staticDir", directory.toString(),
                "staticMapping", "/static"));
        JQuickStaticResourceHandler handler = new JQuickStaticResourceHandler(config);

        JQuickHttpRequest request = JQuickBITestSupport.request("GET", "/static/app.css");
        request.setPath("/static/app.css");
        JQuickHttpResponse response = handler.handle(request);
        assertEquals(200, response.getStatus());
        assertEquals("body{color:red}", response.bodyAsString());
        assertEquals("text/css; charset=UTF-8", response.getHeaders().get("Content-Type"));

        JQuickHttpRequest traversal = JQuickBITestSupport.request("GET", "/static/../secret.txt");
        traversal.setPath("/static/../secret.txt");
        assertEquals(404, handler.handle(traversal).getStatus());
    }
}
