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
import io.github.paohaijiao.bi.core.auth.JQuickSession;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 可持久化会话。主体通过用户仓储在读取时重新绑定，避免序列化接口类型。
 */
@Data
public class JQuickBISession implements JQuickSession {

    private String id;

    private String principalId;

    private String username;

    private long issuedAt;

    private long expiresAt;

    private Map<String, Object> attributes = new LinkedHashMap<String, Object>();

    private transient JQuickPrincipal principal;

    /**
     * 供序列化框架使用。
     */
    public JQuickBISession() {
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public JQuickPrincipal getPrincipal() {
        return principal;
    }

    /**
     * 绑定运行时主体
     */
    public void bindPrincipal(JQuickPrincipal principal) {
        this.principal = principal;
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
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * 设置会话属性
     */
    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(attributes);
    }
}
