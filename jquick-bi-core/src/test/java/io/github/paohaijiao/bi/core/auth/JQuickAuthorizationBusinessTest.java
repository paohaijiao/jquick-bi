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
package io.github.paohaijiao.bi.core.auth;

import io.github.paohaijiao.bi.core.auth.support.JQuickAuthFixtures;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.paohaijiao.bi.core.auth.support.JQuickAuthFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 面向业务场景的访问授权测试：以看板查看、编辑、发布与会话访问为判定对象。
 */
class JQuickAuthorizationBusinessTest {

    private static final long NOW = System.currentTimeMillis();

    @Test
    void viewerReadsAuthorizedDashboardsOnly() {
        JQuickPrincipal viewer = principal("analyst-li", "李分析师", reportViewer());

        assertTrue(JQuickAuthorizationSupport.hasPermission(viewer, SALES_DASHBOARD, READ),
                "报表查看员应能打开销售看板");
        assertTrue(JQuickAuthorizationSupport.hasPermission(viewer, CUSTOMER_DATASET, READ),
                "报表查看员应能查看客户明细数据集");
        assertFalse(JQuickAuthorizationSupport.hasPermission(viewer, SALES_DASHBOARD, EDIT),
                "报表查看员不能修改销售看板");
        assertFalse(JQuickAuthorizationSupport.hasPermission(viewer, SALES_DASHBOARD, PUBLISH),
                "报表查看员不能发布销售看板");
        assertFalse(JQuickAuthorizationSupport.hasPermission(viewer, "operation-dashboard", READ),
                "未授权的运营看板不应被查看员打开");
    }

    @Test
    void editorCanAdjustSalesDashboardButCannotPublish() {
        JQuickPrincipal editor = principal("editor-wang", "王编辑", reportViewer(), reportEditor());

        assertTrue(JQuickAuthorizationSupport.hasPermission(editor, SALES_DASHBOARD, EDIT),
                "兼任编辑岗位后应能调整销售看板");
        assertTrue(JQuickAuthorizationSupport.hasPermission(editor, COST_DASHBOARD, EDIT),
                "编辑权限应覆盖成本看板");
        assertFalse(JQuickAuthorizationSupport.hasPermission(editor, SALES_DASHBOARD, PUBLISH),
                "编辑岗位不包含发布权限");
    }

    @Test
    void publisherCanReleaseCostDashboardButSalesDashboardIsBlockedByCompliance() {
        JQuickPrincipal publisher = principal("publisher-zhao", "赵发布员",
                dashboardPublisher(), salesPublishRestriction());

        assertTrue(JQuickAuthorizationSupport.hasPermission(publisher, COST_DASHBOARD, PUBLISH),
                "合规限制不应影响成本看板发布");
        assertFalse(JQuickAuthorizationSupport.hasPermission(publisher, SALES_DASHBOARD, PUBLISH),
                "销售看板被合规规则单点禁止发布");
    }

    @Test
    void combinedRolesGrantEditRightsAndExplicitDenyStillWins() {
        JQuickPrincipal analyst = principal("analyst-sun", "孙分析师",
                reportViewer(), reportEditor(), dashboardPublisher(), salesPublishRestriction());

        assertTrue(JQuickAuthorizationSupport.hasPermission(analyst, SALES_DASHBOARD, EDIT),
                "多角色叠加后应能编辑销售看板");
        assertTrue(JQuickAuthorizationSupport.hasPermission(analyst, COST_DASHBOARD, PUBLISH),
                "未被禁止的看板仍可发布");
        assertFalse(JQuickAuthorizationSupport.hasPermission(analyst, SALES_DASHBOARD, PUBLISH),
                "任一角色中的拒绝规则应压过其他角色的允许规则");
    }

    @Test
    void administratorWildcardIsOverriddenByExplicitDeny() {
        JQuickPrincipal admin = principal("admin-zhou", "周管理员",
                administrator(), salesPublishRestriction());

        assertTrue(JQuickAuthorizationSupport.hasPermission(admin, CUSTOMER_DATASET, READ));
        assertTrue(JQuickAuthorizationSupport.hasPermission(admin, COST_DASHBOARD, PUBLISH));
        assertFalse(JQuickAuthorizationSupport.hasPermission(admin, SALES_DASHBOARD, PUBLISH),
                "管理员通配符也不能绕过销售看板发布禁令");
    }

    @Test
    void expiredOrAnonymousSessionCannotOpenSalesDashboard() {
        JQuickPrincipal viewer = principal("analyst-li", "李分析师", reportViewer());
        JQuickSession active = session(viewer, NOW - 60_000L, NOW + 600_000L);
        JQuickSession expired = session(viewer, NOW - 1_200_000L, NOW - 600_000L);
        JQuickSession anonymous = session(null, NOW - 60_000L, NOW + 600_000L);

        assertTrue(JQuickAuthorizationSupport.canAccess(active, SALES_DASHBOARD, READ),
                "有效会话的查看员应能打开销售看板");
        assertFalse(JQuickAuthorizationSupport.canAccess(expired, SALES_DASHBOARD, READ),
                "会话过期后不应继续访问看板");
        assertFalse(JQuickAuthorizationSupport.canAccess(anonymous, SALES_DASHBOARD, READ),
                "未绑定主体的会话不应访问看板");
        assertFalse(JQuickAuthorizationSupport.canAccess(null, SALES_DASHBOARD, READ),
                "无会话时不应访问看板");
    }

    @Test
    void publisherRoleControlsReleaseButtonVisibility() {
        JQuickPrincipal publisher = principal("publisher-zhao", "赵发布员", dashboardPublisher());
        JQuickPrincipal viewer = principal("analyst-li", "李分析师", reportViewer());

        assertTrue(JQuickAuthorizationSupport.hasRole(publisher, "publisher"));
        assertTrue(JQuickAuthorizationSupport.hasRole(publisher, "看板发布员"),
                "按角色显示名称也应识别发布岗位");
        assertFalse(JQuickAuthorizationSupport.hasRole(viewer, "publisher"),
                "查看员不应看到发布入口");
    }

    @Test
    void tenantAttributesDoNotGrantAccessWithoutRole() {
        Map<String, Object> eastAttributes = tenantAttributes("tenant-east", "销售部");
        Map<String, Object> northAttributes = tenantAttributes("tenant-north", "销售部");
        JQuickPrincipal eastUser = principal("user-1", "同名用户", eastAttributes, reportViewer());
        JQuickPrincipal northUser = principal("user-2", "同名用户", northAttributes, reportViewer());
        JQuickPrincipal unassignedUser = principal("user-3", "待授权用户", eastAttributes);

        assertTrue(JQuickAuthorizationSupport.hasPermission(eastUser, SALES_DASHBOARD, READ));
        assertTrue(JQuickAuthorizationSupport.hasPermission(northUser, SALES_DASHBOARD, READ),
                "租户属性只用于传递业务上下文，不参与授权判定");
        assertFalse(JQuickAuthorizationSupport.hasPermission(unassignedUser, SALES_DASHBOARD, READ),
                "仅有租户与部门属性但没有角色的用户不能查看看板");
    }
}
