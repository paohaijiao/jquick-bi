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
package io.github.paohaijiao.bi.core.auth;

import java.util.Collection;

/**
 * 角色只读契约。
 *
 * <p>线程安全：实现需保证读取方法不修改内部状态。</p>
 */
public interface JQuickRole {

    /**
     * 返回角色唯一标识。
     *
     * @return 角色标识
     */
    String getId();

    /**
     * 返回角色名称。
     *
     * @return 角色名称
     */
    String getName();

    /**
     * 返回角色包含的权限集合。
     *
     * @return 权限集合
     */
    Collection<JQuickPermission> getPermissions();
}
