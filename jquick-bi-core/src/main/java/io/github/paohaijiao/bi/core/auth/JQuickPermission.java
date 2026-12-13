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

/**
 * 权限只读契约。资源与动作共同定位一条权限规则。
 *
 * <p>线程安全：实现需保证读取方法不修改内部状态。</p>
 */
public interface JQuickPermission {

    /**
     * 返回权限唯一标识。
     *
     * @return 权限标识
     */
    String getId();

    /**
     * 返回受控资源标识，例如画布或数据集标识。
     *
     * @return 资源标识
     */
    String getResource();

    /**
     * 返回动作标识，例如 read、edit、publish。
     *
     * @return 动作标识
     */
    String getAction();

    /**
     * 返回权限生效方式。
     *
     * @return 允许或拒绝
     */
    JQuickPermissionEffect getEffect();
}
