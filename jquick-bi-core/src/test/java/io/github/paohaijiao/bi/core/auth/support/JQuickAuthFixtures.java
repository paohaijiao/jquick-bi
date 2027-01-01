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
package io.github.paohaijiao.bi.core.auth.support;

import io.github.paohaijiao.bi.core.auth.JQuickPermission;
import io.github.paohaijiao.bi.core.auth.JQuickPermissionEffect;
import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.auth.JQuickRole;
import io.github.paohaijiao.bi.core.auth.JQuickSession;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 业务授权场景夹具：销售看板、成本看板与客户明细数据集上的岗位角色与用户会话。
 */
public final class JQuickAuthFixtures {

    public static final String SALES_DASHBOARD = "sales-dashboard";

    public static final String COST_DASHBOARD = "cost-dashboard";

    public static final String CUSTOMER_DATASET = "customer-dataset";

    public static final String READ = "read";

    public static final String EDIT = "edit";

    public static final String PUBLISH = "publish";

    private JQuickAuthFixtures() {
    }

    /** 报表查看员：只读销售看板、成本看板与客户明细。 */
    public static JQuickRole reportViewer() {
        return role("viewer", "报表查看员",
                permission(SALES_DASHBOARD, READ, JQuickPermissionEffect.ALLOW),
                permission(COST_DASHBOARD, READ, JQuickPermissionEffect.ALLOW),
                permission(CUSTOMER_DATASET, READ, JQuickPermissionEffect.ALLOW));
    }

    /** 报表编辑员：可查看并编辑全部看板，但不能发布。 */
    public static JQuickRole reportEditor() {
        return role("editor", "报表编辑员",
                permission("*", READ, JQuickPermissionEffect.ALLOW),
                permission("*", EDIT, JQuickPermissionEffect.ALLOW));
    }

    /** 看板发布员：可发布全部看板。 */
    public static JQuickRole dashboardPublisher() {
        return role("publisher", "看板发布员",
                permission("*", PUBLISH, JQuickPermissionEffect.ALLOW));
    }

    /** 合规限制：销售看板在发布动作上被单点禁止。 */
    public static JQuickRole salesPublishRestriction() {
        return role("sales-publish-block", "销售看板发布禁令",
                permission(SALES_DASHBOARD, PUBLISH, JQuickPermissionEffect.DENY));
    }

    /** 管理员：拥有全部资源与动作。 */
    public static JQuickRole administrator() {
        return role("admin", "系统管理员",
                permission("*", "*", JQuickPermissionEffect.ALLOW));
    }

    public static JQuickPermission permission(String resource, String action, JQuickPermissionEffect effect) {
        return new SimplePermission(resource + ":" + action + ":" + effect, resource, action, effect);
    }

    public static JQuickRole role(String id, String name, JQuickPermission... permissions) {
        return new SimpleRole(id, name, Arrays.asList(permissions));
    }

    public static JQuickPrincipal principal(String id, String name, JQuickRole... roles) {
        return principal(id, name, Collections.<String, Object>emptyMap(), roles);
    }

    public static JQuickPrincipal principal(String id, String name,
                                            Map<String, Object> attributes, JQuickRole... roles) {
        return new SimplePrincipal(id, name, attributes, Arrays.asList(roles));
    }

    public static JQuickSession session(JQuickPrincipal principal, long issuedAt, long expiresAt) {
        String owner = principal == null ? "anonymous" : principal.getId();
        return new SimpleSession("session-" + owner, principal, issuedAt, expiresAt);
    }

    public static Map<String, Object> tenantAttributes(String tenantId, String department) {
        Map<String, Object> attributes = new LinkedHashMap<String, Object>();
        attributes.put("tenantId", tenantId);
        attributes.put("department", department);
        return attributes;
    }

    private static final class SimplePermission implements JQuickPermission {

        private final String id;

        private final String resource;

        private final String action;

        private final JQuickPermissionEffect effect;

        private SimplePermission(String id, String resource, String action, JQuickPermissionEffect effect) {
            this.id = id;
            this.resource = resource;
            this.action = action;
            this.effect = effect;
        }
        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getResource() {
            return resource;
        }

        @Override
        public String getAction() {
            return action;
        }

        @Override
        public JQuickPermissionEffect getEffect() {
            return effect;
        }
    }

    private static final class SimpleRole implements JQuickRole {

        private final String id;

        private final String name;

        private final Collection<JQuickPermission> permissions;

        private SimpleRole(String id, String name, Collection<JQuickPermission> permissions) {
            this.id = id;
            this.name = name;
            this.permissions = Collections.unmodifiableCollection(permissions);
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Collection<JQuickPermission> getPermissions() {
            return permissions;
        }
    }

    private static final class SimplePrincipal implements JQuickPrincipal {

        private final String id;

        private final String name;

        private final Map<String, Object> attributes;

        private final Collection<JQuickRole> roles;

        private SimplePrincipal(String id, String name, Map<String, Object> attributes, Collection<JQuickRole> roles) {
            this.id = id;
            this.name = name;
            this.attributes = Collections.unmodifiableMap(new LinkedHashMap<String, Object>(attributes));
            this.roles = Collections.unmodifiableCollection(roles);
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Collection<JQuickRole> getRoles() {
            return roles;
        }

        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }
    }

    private static final class SimpleSession implements JQuickSession {

        private final String id;

        private final JQuickPrincipal principal;

        private final long issuedAt;

        private final long expiresAt;

        private SimpleSession(String id, JQuickPrincipal principal, long issuedAt, long expiresAt) {
            this.id = id;
            this.principal = principal;
            this.issuedAt = issuedAt;
            this.expiresAt = expiresAt;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public JQuickPrincipal getPrincipal() {
            return principal;
        }

        @Override
        public long getIssuedAt() {
            return issuedAt;
        }

        @Override
        public long getExpiresAt() {
            return expiresAt;
        }

        @Override
        public Map<String, Object> getAttributes() {
            return Collections.emptyMap();
        }
    }
}
