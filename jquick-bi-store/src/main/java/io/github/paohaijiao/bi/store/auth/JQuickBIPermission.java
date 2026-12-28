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
import io.github.paohaijiao.bi.core.auth.JQuickPermissionEffect;
import lombok.Data;

/**
 * 可持久化的权限条目。
 */
@Data
public class JQuickBIPermission implements JQuickPermission {

    private String id;

    private String resource;

    private String action;

    private JQuickPermissionEffect effect = JQuickPermissionEffect.ALLOW;

    /**
     * 供序列化框架使用。
     */
    public JQuickBIPermission() {
    }

    /**
     * 构造权限条目
     */
    public JQuickBIPermission(String id, String resource, String action, JQuickPermissionEffect effect) {
        this.id = id;
        this.resource = resource;
        this.action = action;
        this.effect = effect == null ? JQuickPermissionEffect.ALLOW : effect;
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

    /**
     * 设置生效方式。
     *
     * @param effect 生效方式
     */
    public void setEffect(JQuickPermissionEffect effect) {
        this.effect = effect == null ? JQuickPermissionEffect.ALLOW : effect;
    }
}
