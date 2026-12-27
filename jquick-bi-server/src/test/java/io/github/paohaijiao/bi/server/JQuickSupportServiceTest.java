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
import io.github.paohaijiao.bi.core.ops.JQuickShareToken;
import io.github.paohaijiao.bi.server.config.JQuickConfigLoader;
import io.github.paohaijiao.bi.server.config.JQuickConfigStore;
import io.github.paohaijiao.bi.server.http.jdk.JQuickServer;
import io.github.paohaijiao.bi.server.ops.JQuickBILocalizedMessages;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.ops.JQuickBIShareTokenService;
import io.github.paohaijiao.bi.server.render.JQuickBISensitiveMasker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JQuickSupportServiceTest {

    @Test
    void shareTokenSupportsVerifyRevokeAndExpiry() {
        JQuickBIShareTokenService service = new JQuickBIShareTokenService();
        JQuickShareToken token = service.issue("canvas-1", "user-1", 3600L);
        assertEquals("canvas-1", service.verify(token.getToken()));

        service.revoke(token.getToken());
        assertThrows(JQuickBIException.class, () -> service.verify(token.getToken()));
        assertEquals(1, service.purgeExpired());

        JQuickShareToken expired = service.issue("canvas-2", "user-1", 3600L);
        expired.setExpiresAt(System.currentTimeMillis() - 1L);
        assertThrows(JQuickBIException.class, () -> service.verify(expired.getToken()));
        assertEquals(1, service.purgeExpired());
    }

    @Test
    void sensitiveFieldsAreMasked() {
        JQuickBISensitiveMasker masker = new JQuickBISensitiveMasker(true);
        assertEquals("138****5678", masker.mask("13812345678"));
        assertEquals("1101**********1234", masker.mask("110101199001011234"));
        assertEquals("13812345678", new JQuickBISensitiveMasker(false).mask("13812345678"));
    }

    @Test
    void localizedMessageFallsBackWhenKeyIsMissing() {
        String message = JQuickBILocalizedMessages.message(
                JQuickBITestSupport.context(), "missing.key", "默认文案 %s", "参数");
        assertEquals("默认文案 参数", message);
    }

    @Test
    void serverStopWithoutStartIsSafe() {
        JQuickConfigStore store = new JQuickConfigStore(
                JQuickConfigLoader.fromProperties("server.port=18080\n"), null);
        JQuickServer server = new JQuickServer(store, new io.github.paohaijiao.bi.server.http.routing.JQuickRouter(
                JQuickBITestSupport.config("/bi"),
                new io.github.paohaijiao.bi.server.http.session.JQuickSessionManager(1800)),
                new JQuickBIMetrics());
        assertFalse(server.isRunning());
        server.stop();
        assertFalse(server.isRunning());
        assertTrue(server.getPort() == 18080);
    }
}
