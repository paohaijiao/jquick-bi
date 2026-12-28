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

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.auth.*;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;
import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuthProvider;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.storage.JQuickStorageRegistry;
import lombok.Data;

import java.util.*;

/**
 * 默认鉴权实现。用户、角色与会话均经存储 SPI 持久化。
 */
@Priority(100)
@Data
public final class JQuickBIStoreAuthProvider implements JQuickAuthProvider {

    public static final String ID = "bi-store";

    public static final String SESSION_TTL_PROPERTY = "jquick.bi.auth.session.ttlMillis";

    private static final long DEFAULT_SESSION_TTL = 2L * 60L * 60L * 1000L;

    private final JQuickAuthRepository repository;

    private final long sessionTtlMillis;

    /**
     * 供 SPI 实例化。
     */
    public JQuickBIStoreAuthProvider() {
        this(JQuickStorageRegistry.resolve(), defaultTtl());
    }

    /**
     * 使用指定存储创建鉴权实现
     */
    public JQuickBIStoreAuthProvider(JQuickStorage storage, long sessionTtlMillis) {
        if (sessionTtlMillis <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "会话有效期必须大于 0");
        }
        this.repository = new JQuickAuthRepository(storage);
        this.sessionTtlMillis = sessionTtlMillis;
    }

    private static long defaultTtl() {
        String configured = System.getProperty(SESSION_TTL_PROPERTY);
        if (configured == null || configured.trim().isEmpty()) {
            return DEFAULT_SESSION_TTL;
        }
        try {
            long value = Long.parseLong(configured);
            return value > 0 ? value : DEFAULT_SESSION_TTL;
        } catch (NumberFormatException ignored) {
            return DEFAULT_SESSION_TTL;
        }
    }

    private static boolean matches(String pattern, String value) {
        if (pattern == null || "*".equals(pattern) || value == null) {
            return true;
        }
        return pattern.equals(value);
    }

    private static void requireToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "会话令牌不能为空");
        }
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JQuickSession login(String username, String credential, JQuickBIContext context) {
        if (username == null || username.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "用户名不能为空");
        }
        if (credential == null || credential.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "凭据不能为空");
        }
        JQuickBIUser user = repository.findUser(username);
        if (user == null || !user.isEnabled()) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_FAILED, "用户不存在或已停用");
        }
        if (!JQuickPasswordHasher.verify(credential, user.getPasswordHash())) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_FAILED, "用户名或凭据错误");
        }
        return issue(user, context);
    }

    @Override
    public JQuickSession refresh(String sessionToken, JQuickBIContext context) {
        requireToken(sessionToken);
        JQuickBISession current = repository.findSession(sessionToken);
        if (current == null || !current.isValid()) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_TOKEN_EXPIRED, "会话无效或已过期");
        }
        if (!(current.getPrincipal() instanceof JQuickBIUser)) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_TOKEN_EXPIRED, "会话主体不存在");
        }
        repository.deleteSession(sessionToken);
        return issue((JQuickBIUser) current.getPrincipal(), context);
    }

    @Override
    public void logout(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            return;
        }
        repository.deleteSession(sessionToken);
    }

    @Override
    public boolean hasPermission(JQuickPrincipal principal, String resource, String action) {
        if (principal == null || principal.getRoles() == null) {
            return false;
        }
        boolean allowed = false;
        for (JQuickRole role : principal.getRoles()) {
            if (role == null || role.getPermissions() == null) {
                continue;
            }
            for (JQuickPermission permission : role.getPermissions()) {
                if (permission == null || !matches(permission.getResource(), resource)
                        || !matches(permission.getAction(), action)) {
                    continue;
                }
                if (permission.getEffect() == JQuickPermissionEffect.DENY) {
                    return false;
                }
                allowed = true;
            }
        }
        return allowed;
    }

    @Override
    public boolean hasRole(JQuickPrincipal principal, String role) {
        if (principal == null || role == null || principal.getRoles() == null) {
            return false;
        }
        for (JQuickRole item : principal.getRoles()) {
            if (item == null) {
                continue;
            }
            if (role.equals(item.getId()) || role.equals(item.getName())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public JQuickDataPermission getDataPermission(JQuickPrincipal principal, String dataSetDefinitionId) {
        if (principal == null) {
            throw JQuickBIException.of(JQuickErrorCode.PERMISSION_DENIED, "授权主体不能为空");
        }
        if (dataSetDefinitionId == null || dataSetDefinitionId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义标识不能为空");
        }
        if (!hasPermission(principal, dataSetDefinitionId, "read") && !hasPermission(principal, "*", "read")) {
            throw JQuickBIException.of(JQuickErrorCode.PERMISSION_DENIED, "主体无数据集访问权限: " + dataSetDefinitionId);
        }
        JQuickDataPermission result = new JQuickDataPermission();
        result.setDataSetDefinitionId(dataSetDefinitionId);
        result.setPrincipalId(principal.getId());
        List<JQuickQueryFilter> filters = new ArrayList<JQuickQueryFilter>();
        List<String> masked = new ArrayList<String>();
        boolean failClosed = true;
        for (JQuickRole role : principal.getRoles()) {
            if (!(role instanceof JQuickBIRole)) {
                continue;
            }
            for (JQuickBIDataRule rule : ((JQuickBIRole) role).getDataRules()) {
                if (rule == null || !dataSetDefinitionId.equals(rule.getDataSetDefinitionId())) {
                    continue;
                }
                filters.addAll(rule.getRowFilters());
                masked.addAll(rule.getMaskedColumns());
                failClosed = failClosed || rule.isFailClosed();
            }
        }
        result.setRowFilters(filters);
        result.setMaskedColumns(masked);
        result.setFailClosed(failClosed);
        return result;
    }

    private JQuickSession issue(JQuickBIUser user, JQuickBIContext context) {
        long now = System.currentTimeMillis();
        JQuickBISession session = new JQuickBISession();
        session.setId(UUID.randomUUID().toString());
        session.setUsername(user.getUsername());
        session.setPrincipalId(user.getUsername());
        session.setIssuedAt(now);
        session.setExpiresAt(now + sessionTtlMillis);
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("tenantId", context == null || context.getTenantId() == null ? "" : context.getTenantId());
        attributes.put("traceId", context == null || context.getTraceId() == null ? "" : context.getTraceId());
        session.setAttributes(attributes);
        session.bindPrincipal(user);
        repository.saveSession(session);
        return session;
    }
}
