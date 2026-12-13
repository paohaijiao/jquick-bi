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
package io.github.paohaijiao.bi.core.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 看板快照分享令牌。
 *
 * <p>线程安全：构造完成后字段只读。</p>
 */
public class JQuickShareToken {

    private String token;

    private String canvasId;

    private String principal;

    private long createdAt;

    private long expiresAt;

    private boolean revoked;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickShareToken() {
    }

    /**
     * 返回令牌值。
     *
     * @return 令牌值
     */
    public String getToken() {
        return token;
    }

    /**
     * 设置令牌值。
     *
     * @param token 令牌值，不可为空
     */
    public void setToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "分享令牌不能为空");
        }
        this.token = token;
    }

    /**
     * 返回看板标识。
     *
     * @return 看板标识
     */
    public String getCanvasId() {
        return canvasId;
    }

    /**
     * 设置看板标识。
     *
     * @param canvasId 看板标识，不可为空
     */
    public void setCanvasId(String canvasId) {
        if (canvasId == null || canvasId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "看板标识不能为空");
        }
        this.canvasId = canvasId;
    }

    /**
     * 返回签发主体。
     *
     * @return 签发主体
     */
    public String getPrincipal() {
        return principal;
    }

    /**
     * 设置签发主体。
     *
     * @param principal 签发主体
     */
    public void setPrincipal(String principal) {
        this.principal = principal;
    }

    /**
     * 返回签发时间。
     *
     * @return 签发时间，Epoch 毫秒
     */
    public long getCreatedAt() {
        return createdAt;
    }

    /**
     * 设置签发时间。
     *
     * @param createdAt 签发时间
     */
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * 返回过期时间。
     *
     * @return 过期时间，Epoch 毫秒
     */
    public long getExpiresAt() {
        return expiresAt;
    }

    /**
     * 设置过期时间。
     *
     * @param expiresAt 过期时间
     */
    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    /**
     * 返回是否已撤销。
     *
     * @return 已撤销返回 true
     */
    public boolean isRevoked() {
        return revoked;
    }

    /**
     * 设置是否已撤销。
     *
     * @param revoked 是否撤销
     */
    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    /**
     * 判断令牌当前是否可用。
     *
     * @return 未撤销且未过期返回 true
     */
    public boolean isValid() {
        return !revoked && expiresAt > System.currentTimeMillis();
    }
}
