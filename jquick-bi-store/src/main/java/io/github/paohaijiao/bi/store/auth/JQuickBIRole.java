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

import io.github.paohaijiao.bi.core.auth.JQuickPermission;
import io.github.paohaijiao.bi.core.auth.JQuickRole;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 可持久化的角色。
 */
@Data
public class JQuickBIRole implements JQuickRole {

    private String id;

    private String name;

    private List<JQuickBIPermission> permissionItems = new ArrayList<JQuickBIPermission>();

    private List<JQuickBIDataRule> dataRules = new ArrayList<JQuickBIDataRule>();

    /**
     * 供序列化框架使用。
     */
    public JQuickBIRole() {
    }

    /**
     * 构造角色
     */
    public JQuickBIRole(String id, String name) {
        this.id = id;
        this.name = name;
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
        return Collections.<JQuickPermission>unmodifiableList(new ArrayList<JQuickPermission>(permissionItems));
    }

    /**
     * 返回可持久化的权限条目
     */
    public List<JQuickBIPermission> getPermissionItems() {
        return Collections.unmodifiableList(permissionItems);
    }

    /**
     * 设置权限条目
     */
    public void setPermissionItems(List<JQuickBIPermission> permissionItems) {
        this.permissionItems = permissionItems == null ? new ArrayList<JQuickBIPermission>() : new ArrayList<JQuickBIPermission>(permissionItems);
    }

    /**
     * 添加权限条目
     */
    public JQuickBIRole permission(JQuickBIPermission permission) {
        if (permission != null) {
            permissionItems.add(permission);
        }
        return this;
    }

    /**
     * 返回数据权限规则
     */
    public List<JQuickBIDataRule> getDataRules() {
        return Collections.unmodifiableList(dataRules);
    }

    /**
     * 设置数据权限规则
     */
    public void setDataRules(List<JQuickBIDataRule> dataRules) {
        this.dataRules = dataRules == null ? new ArrayList<JQuickBIDataRule>() : new ArrayList<JQuickBIDataRule>(dataRules);
    }

    /**
     * 添加数据权限规则
     */
    public JQuickBIRole dataRule(JQuickBIDataRule rule) {
        if (rule != null) {
            dataRules.add(rule);
        }
        return this;
    }
}
