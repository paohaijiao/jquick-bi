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
package io.github.paohaijiao.bi.server.http.session;

import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;
import io.github.paohaijiao.bi.core.auth.JQuickSession;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 Cookie 会话。
 */
@Data
public class JQuickBISession implements JQuickSession {

    private final String id;

    private final JQuickPrincipal principal;

    private final long issuedAt;

    private final long expiresAt;

    private final String csrfToken;

    private final Map<String, Object> attributes;

    public JQuickBISession(String id, JQuickPrincipal principal, long issuedAt, long expiresAt, String csrfToken, Map<String, Object> attributes) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "会话标识不能为空");
        }
        this.id = id;
        this.principal = principal;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.csrfToken = csrfToken;
        this.attributes = attributes == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(attributes);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public JQuickPrincipal getPrincipal() {
        return principal;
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

}
