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
package io.github.paohaijiao.bi.core.spi.infra;

import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.auth.JQuickSession;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.query.JQuickDataPermission;

/**
 * 认证授权 SPI。实现产出的数据权限条件交给查询层合并，本接口不拼接数据源条件。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickAuthProvider {

    /**
     * 返回鉴权实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 校验凭据并签发会话。
     *
     * @param username   用户名，不可为空
     * @param credential 凭据，不可为空
     * @param context    BI 上下文
     * @return 会话
     * @throws JQuickBIException 凭据错误或认证失败
     */
    JQuickSession login(String username, String credential, JQuickBIContext context);

    /**
     * 续期会话。
     *
     * @param sessionToken 会话令牌
     * @param context      BI 上下文
     * @return 新会话
     * @throws JQuickBIException 令牌无效或已过期
     */
    JQuickSession refresh(String sessionToken, JQuickBIContext context);

    /**
     * 注销会话。
     *
     * @param sessionToken 会话令牌
     */
    void logout(String sessionToken);

    /**
     * 判断主体是否具备指定资源上的动作权限。
     *
     * @param principal 授权主体
     * @param resource  资源标识
     * @param action    动作标识
     * @return 具备权限返回 true
     */
    boolean hasPermission(JQuickPrincipal principal, String resource, String action);

    /**
     * 判断主体是否具备指定角色。
     *
     * @param principal 授权主体
     * @param role      角色标识
     * @return 具备角色返回 true
     */
    boolean hasRole(JQuickPrincipal principal, String role);

    /**
     * 产出指定数据集的数据权限条件。
     *
     * @param principal           授权主体
     * @param dataSetDefinitionId 数据集定义标识
     * @return 数据权限条件，不可返回 null
     * @throws JQuickBIException 主体无数据集访问权限
     */
    JQuickDataPermission getDataPermission(JQuickPrincipal principal, String dataSetDefinitionId);
}
