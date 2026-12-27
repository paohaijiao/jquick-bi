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
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;
import io.github.paohaijiao.bi.server.http.session.JQuickSessionManager;
import io.github.paohaijiao.bi.server.http.routing.JQuickRouter;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickAuthInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickCorsInterceptor;
import io.github.paohaijiao.bi.server.http.interceptor.JQuickCsrfInterceptor;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JQuickRouterTest {

    private static JQuickRouter newRouter(JQuickServerConfig config) {
        JQuickRouter router = new JQuickRouter(config,
                new JQuickSessionManager(config.getSessionTimeoutSeconds()));
        router.addInterceptor(new JQuickCorsInterceptor());
        router.addInterceptor(new JQuickCsrfInterceptor("/share/issue"));
        router.addInterceptor(new JQuickAuthInterceptor(config.getStaticMapping()));
        router.register("GET", "/health", request -> JQuickHttpResponse.text(200, "UP"));
        router.register("GET", "/ping", request -> JQuickHttpResponse.text(200, "pong"));
        router.register("POST", "/write", request -> JQuickHttpResponse.text(200, "written"));
        return router;
    }

    private static void missingHeaders(JQuickHttpRequest request, JQuickServerConfig config,
                                       JQuickBISession session, String csrf) {
        java.util.Map<String, String> headers = new java.util.LinkedHashMap<String, String>();
        headers.put("Cookie", config.getSessionCookieName() + "=" + session.getId());
        if (csrf != null) {
            headers.put("x-quick-bi-csrf", csrf);
        }
        request.setHeaders(headers);
    }

    @Test
    void contextPathAndTraversalAreEnforced() {
        JQuickServerConfig config = JQuickBITestSupport.config("/bi");
        JQuickRouter router = newRouter(config);

        JQuickHttpRequest ping = JQuickBITestSupport.request("GET", "/bi/ping");
        JQuickHttpResponse response = router.route(ping);
        assertEquals(401, response.getStatus());

        JQuickHttpRequest wrongContext = JQuickBITestSupport.request("GET", "/other/ping");
        assertEquals(400, router.route(wrongContext).getStatus());

        JQuickHttpRequest traversal = JQuickBITestSupport.request("GET", "/bi/../secret");
        assertEquals(400, router.route(traversal).getStatus());
    }

    @Test
    void authenticatedRequestPassesAndCorsPreflightShortCircuits() {
        JQuickServerConfig config = JQuickBITestSupport.config("/bi");
        JQuickRouter router = newRouter(config);
        JQuickBISession session = router.getSessionManager().authenticate(
                null, JQuickBITestAuthProvider.PRINCIPAL);

        JQuickHttpRequest ping = JQuickBITestSupport.request("GET", "/bi/ping");
        ping.setHeaders(Collections.singletonMap("Cookie",
                config.getSessionCookieName() + "=" + session.getId()));
        JQuickHttpResponse response = router.route(ping);
        assertEquals(200, response.getStatus());
        assertEquals("pong", response.bodyAsString());

        JQuickHttpRequest preflight = JQuickBITestSupport.request("OPTIONS", "/bi/ping");
        JQuickHttpResponse preflightResponse = router.route(preflight);
        assertEquals(204, preflightResponse.getStatus());
        assertEquals("*", preflightResponse.getHeaders().get("Access-Control-Allow-Origin"));
    }

    @Test
    void csrfAndAuthChecksBlockWriteBypass() {
        JQuickServerConfig config = JQuickBITestSupport.config("/bi");
        JQuickRouter router = newRouter(config);
        JQuickBISession session = router.getSessionManager().authenticate(
                null, JQuickBITestAuthProvider.PRINCIPAL);

        JQuickHttpRequest missingToken = JQuickBITestSupport.request("POST", "/bi/write");
        missingHeaders(missingToken, config, session, null);
        assertEquals(403, router.route(missingToken).getStatus());

        JQuickHttpRequest valid = JQuickBITestSupport.request("POST", "/bi/write");
        missingHeaders(valid, config, session, session.getCsrfToken());
        JQuickHttpResponse response = router.route(valid);
        assertEquals(200, response.getStatus());
        assertEquals("written", response.bodyAsString());
    }

    @Test
    void loginRotatesSessionAndCsrfToken() {
        JQuickSessionManager sessions = new JQuickSessionManager(1800);
        JQuickBISession anonymous = sessions.create();
        JQuickBISession authenticated = sessions.authenticate(
                anonymous.getId(), JQuickBITestAuthProvider.PRINCIPAL);

        assertNotEquals(anonymous.getId(), authenticated.getId());
        assertNotEquals(anonymous.getCsrfToken(), authenticated.getCsrfToken());
        assertNull(sessions.get(anonymous.getId()));
        assertNotNull(sessions.get(authenticated.getId()));
        assertEquals(JQuickBITestAuthProvider.PRINCIPAL, authenticated.getPrincipal());
        assertTrue(sessions.size() == 1);
    }
}
