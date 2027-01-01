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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.auth.JQuickRole;
import io.github.paohaijiao.bi.core.auth.JQuickSession;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuthProvider;
import io.github.paohaijiao.bi.server.http.session.JQuickBISession;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * 测试中经 SPI 注册的鉴权实现。
 */
@Priority(1)
public class JQuickBITestAuthProvider implements JQuickAuthProvider {

    public static final JQuickPrincipal PRINCIPAL = new JQuickBITestPrincipal();

    @Override
    public String getId() {
        return "test-auth";
    }

    @Override
    public JQuickSession login(String username, String credential, JQuickBIContext context) {
        long now = System.currentTimeMillis();
        return new JQuickBISession("login-session", PRINCIPAL, now,
                now + 3600000L, "login-csrf", Collections.<String, Object>emptyMap());
    }

    @Override
    public JQuickSession refresh(String sessionToken, JQuickBIContext context) {
        return login(sessionToken, "", context);
    }

    @Override
    public void logout(String sessionToken) {
    }

    @Override
    public boolean hasPermission(JQuickPrincipal principal, String resource, String action) {
        return principal != null;
    }

    @Override
    public boolean hasRole(JQuickPrincipal principal, String role) {
        return principal != null;
    }

    @Override
    public JQuickDataPermission getDataPermission(JQuickPrincipal principal,
                                                  String dataSetDefinitionId) {
        return new JQuickDataPermission();
    }

    /**
     * 测试主体。
     */
    public static final class JQuickBITestPrincipal implements JQuickPrincipal {

        @Override
        public String getId() {
            return "test-user";
        }

        @Override
        public String getName() {
            return "测试用户";
        }

        @Override
        public Collection<JQuickRole> getRoles() {
            return Collections.emptyList();
        }

        @Override
        public Map<String, Object> getAttributes() {
            return Collections.emptyMap();
        }
    }
}
