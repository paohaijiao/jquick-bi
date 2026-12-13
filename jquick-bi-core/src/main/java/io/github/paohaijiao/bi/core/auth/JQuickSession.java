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

import java.util.Map;

/**
 * 会话只读契约。会话持久化与续期由鉴权模块负责。
 *
 * <p>线程安全：实现需保证读取方法不修改内部状态。</p>
 */
public interface JQuickSession {

    /**
     * 返回会话标识。
     *
     * @return 会话标识
     */
    String getId();

    /**
     * 返回会话对应的授权主体。
     *
     * @return 授权主体
     */
    JQuickPrincipal getPrincipal();

    /**
     * 返回会话签发时间，Epoch 毫秒。
     *
     * @return 签发时间
     */
    long getIssuedAt();

    /**
     * 返回会话过期时间，Epoch 毫秒。
     *
     * @return 过期时间
     */
    long getExpiresAt();

    /**
     * 返回会话属性。
     *
     * @return 只读属性映射
     */
    Map<String, Object> getAttributes();

    /**
     * 判断会话是否仍然有效。
     *
     * @return 未过期且主体非空时返回 true
     */
    default boolean isValid() {
        return getPrincipal() != null && getExpiresAt() > System.currentTimeMillis();
    }
}
