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

import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.auth.JQuickRole;
import lombok.Data;

import java.util.*;

/**
 * 可持久化的用户主体。密码仅保存加盐散列结果。
 */
@Data
public class JQuickBIUser implements JQuickPrincipal {

    private String id;

    private String username;

    private String displayName;

    private String passwordHash;

    private boolean enabled = true;

    private List<JQuickBIRole> roleItems = new ArrayList<JQuickBIRole>();

    private Map<String, Object> attributes = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用。
     */
    public JQuickBIUser() {
    }

    /**
     * 构造用户并设置初始密码
     */
    public JQuickBIUser(String username, String displayName, String password) {
        this.username = username;
        this.id = username;
        this.displayName = displayName;
        setPassword(password);
    }

    /**
     * 设置明文密码并立即转换为散列值
     */
    public void setPassword(String password) {
        this.passwordHash = JQuickPasswordHasher.hash(password);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return displayName == null || displayName.trim().isEmpty() ? username : displayName;
    }

    @Override
    public Collection<JQuickRole> getRoles() {
        return Collections.<JQuickRole>unmodifiableList(new ArrayList<JQuickRole>(roleItems));
    }

    /**
     * 返回可持久化的角色列表
     */
    public List<JQuickBIRole> getRoleItems() {
        return Collections.unmodifiableList(roleItems);
    }

    /**
     * 设置角色列表
     */
    public void setRoleItems(List<JQuickBIRole> roleItems) {
        this.roleItems = roleItems == null ? new ArrayList<JQuickBIRole>() : new ArrayList<JQuickBIRole>(roleItems);
    }

    /**
     * 添加角色
     */
    public JQuickBIUser role(JQuickBIRole role) {
        if (role != null) {
            roleItems.add(role);
        }
        return this;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * 设置主体属性
     */
    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(attributes);
    }
}
