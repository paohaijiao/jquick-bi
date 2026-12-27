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

package io.github.paohaijiao.bi.server.http.interceptor;

import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * io/github/paohaijiao/bi/server/http/interceptor 包级业务测试：CORS 预检与响应头注入。
 */
class InterceptorPackageTest {

    /**
     * 校验 CORS 拦截器处理 OPTIONS 预检请求并注入跨域响应头。
     */
    @Test
    void corsInterceptorHandlesPreflightAndAddsHeaders() {
        JQuickCorsInterceptor cors = new JQuickCorsInterceptor("https://bi.example.com");

        JQuickHttpRequest preflight = new JQuickHttpRequest();
        preflight.setMethod("OPTIONS");
        JQuickHttpResponse preflightResponse = cors.before(preflight);
        assertNotNull(preflightResponse);
        assertEquals(204, preflightResponse.getStatus());
        assertEquals("https://bi.example.com",
                preflightResponse.getHeaders().get("Access-Control-Allow-Origin"));

        JQuickHttpRequest get = new JQuickHttpRequest();
        get.setMethod("GET");
        assertNull(cors.before(get));
        JQuickHttpResponse response = new JQuickHttpResponse();
        cors.after(get, response);
        assertEquals("*", new JQuickCorsInterceptor().before(preflight)
                .getHeaders().get("Access-Control-Allow-Origin"));
        assertNotNull(response.getHeaders().get("Access-Control-Allow-Methods"));
    }
}
