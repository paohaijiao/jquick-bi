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
package io.github.paohaijiao.bi.store.auth;

import io.github.paohaijiao.bi.core.auth.JQuickPermissionEffect;
import io.github.paohaijiao.bi.core.auth.JQuickSession;
import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentCodec;
import io.github.paohaijiao.bi.store.storage.JQuickJsonStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickAuthProviderTest {

    @TempDir
    Path tempDir;

    private JQuickJsonStorage storage;

    private JQuickBIStoreAuthProvider provider;

    private JQuickBIUser alice;

    private JQuickBIUser bob;

    @BeforeEach
    void setUp() {
        storage = new JQuickJsonStorage(tempDir.resolve("auth").toFile());
        provider = new JQuickBIStoreAuthProvider(storage, 60000L);

        JQuickBIRole viewer = new JQuickBIRole("viewer", "查看者")
                .permission(new JQuickBIPermission("p1", "sales", "read", JQuickPermissionEffect.ALLOW))
                .dataRule(new JQuickBIDataRule("sales").equal("tenant", "t1").mask("phone"));
        JQuickBIRole restricted = new JQuickBIRole("restricted", "受限者")
                .permission(new JQuickBIPermission("p2", "secret", "read", JQuickPermissionEffect.DENY))
                .permission(new JQuickBIPermission("p3", "*", "read", JQuickPermissionEffect.ALLOW));

        provider.getRepository().saveRole(viewer);
        provider.getRepository().saveRole(restricted);

        alice = new JQuickBIUser("alice", "Alice", "secret123");
        alice.setRoleItems(Arrays.asList(viewer));
        bob = new JQuickBIUser("bob", "Bob", "bob-pass");
        bob.setRoleItems(Arrays.asList(restricted));
        provider.getRepository().saveUser(alice);
        provider.getRepository().saveUser(bob);
    }

    @Test
    void loginIssuesValidSessionAndRejectsBadCredentials() {
        JQuickBIContext context = JQuickBIContext.builder().tenantId("t1").build();
        JQuickSession session = provider.login("alice", "secret123", context);
        assertTrue(session.isValid());
        assertEquals("t1", session.getAttributes().get("tenantId"));
        assertNotEquals("", session.getId());

        JQuickBIException failure = assertThrows(JQuickBIException.class,
                () -> provider.login("alice", "wrong", context));
        assertEquals(JQuickErrorCode.AUTH_FAILED, failure.getErrorCode());
    }

    @Test
    void permissionsUseDenyPrecedenceAndRolesAreReadable() {
        assertTrue(provider.hasPermission(alice, "sales", "read"));
        assertFalse(provider.hasPermission(alice, "sales", "publish"));
        assertTrue(provider.hasRole(alice, "viewer"));
        assertFalse(provider.hasRole(alice, "restricted"));

        assertTrue(provider.hasPermission(bob, "other", "read"));
        assertFalse(provider.hasPermission(bob, "secret", "read"));
    }

    @Test
    void dataPermissionMergesRulesAndFailsClosedForUnknownDataSet() {
        JQuickDataPermission permission = provider.getDataPermission(alice, "sales");
        assertEquals("sales", permission.getDataSetDefinitionId());
        assertEquals("alice", permission.getPrincipalId());
        assertEquals(1, permission.getRowFilters().size());
        assertEquals("tenant", permission.getRowFilters().get(0).getField());
        assertEquals("t1", permission.getRowFilters().get(0).getValue());
        assertTrue(permission.getMaskedColumns().contains("phone"));
        assertTrue(permission.isFailClosed());

        JQuickBIException denied = assertThrows(JQuickBIException.class,
                () -> provider.getDataPermission(alice, "unknown"));
        assertEquals(JQuickErrorCode.PERMISSION_DENIED, denied.getErrorCode());
    }

    @Test
    void passwordIsStoredOnlyAsSaltedHash() {
        Map<String, Object> document = storage.load(JQuickAuthRepository.USER_NAMESPACE, "alice");
        String json = JQuickDocumentCodec.toJson(document);
        assertFalse(json.contains("secret123"));
        assertTrue(String.valueOf(document.get("passwordHash")).startsWith("PBKDF2$"));
        assertTrue(JQuickPasswordHasher.verify("secret123",
                String.valueOf(document.get("passwordHash"))));
    }

    @Test
    void sessionsPersistAndRotateOnRefresh() {
        JQuickBIContext context = JQuickBIContext.builder().tenantId("t1").build();
        JQuickSession first = provider.login("alice", "secret123", context);
        assertTrue(provider.getRepository().listSessions().contains(first.getId()));

        JQuickBIStoreAuthProvider restarted = new JQuickBIStoreAuthProvider(storage, 60000L);
        JQuickSession second = restarted.refresh(first.getId(), context);
        assertNotEquals(first.getId(), second.getId());
        assertTrue(second.isValid());

        JQuickBIException expired = assertThrows(JQuickBIException.class,
                () -> restarted.refresh(first.getId(), context));
        assertEquals(JQuickErrorCode.AUTH_TOKEN_EXPIRED, expired.getErrorCode());

        restarted.logout(second.getId());
        assertThrows(JQuickBIException.class, () -> restarted.refresh(second.getId(), context));
    }

    @Test
    void loginRequiresPrincipalWithRolesAfterReload() {
        JQuickBIUser loaded = provider.getRepository().findUser("alice");
        JQuickPrincipal principal = loaded;
        assertEquals(1, principal.getRoles().size());
        assertEquals("viewer", principal.getRoles().iterator().next().getId());
    }
}
