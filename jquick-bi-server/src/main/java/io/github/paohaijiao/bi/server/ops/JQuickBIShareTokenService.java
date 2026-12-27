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
package io.github.paohaijiao.bi.server.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.ops.JQuickShareToken;

import java.util.*;

/**
 * 看板快照分享令牌。负责签发、校验、撤销与过期回收。
 */
public class JQuickBIShareTokenService {

    private final Map<String, JQuickShareToken> tokens = Collections.synchronizedMap(new LinkedHashMap<String, JQuickShareToken>());

    /**
     * 签发令牌。
     */
    public JQuickShareToken issue(String canvasId, String principal, long ttlSeconds) {
        if (canvasId == null || canvasId.trim().isEmpty() || ttlSeconds <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "看板标识与有效期不合法");
        }
        long now = System.currentTimeMillis();
        JQuickShareToken token = new JQuickShareToken();
        token.setToken(UUID.randomUUID().toString());
        token.setCanvasId(canvasId);
        token.setPrincipal(principal);
        token.setCreatedAt(now);
        token.setExpiresAt(now + ttlSeconds * 1000L);
        tokens.put(token.getToken(), token);
        return token;
    }

    /**
     * 校验令牌并返回关联看板。
     */
    public String verify(String value) {
        JQuickShareToken token = value == null ? null : tokens.get(value);
        if (token == null || !token.isValid()) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_TOKEN_EXPIRED, "分享令牌无效或已过期");
        }
        return token.getCanvasId();
    }

    public void revoke(String value) {
        JQuickShareToken token = value == null ? null : tokens.get(value);
        if (token != null) {
            token.setRevoked(true);
        }
    }

    /**
     * 回收过期令牌。
     *
     * @return 回收数量
     */
    public int purgeExpired() {
        int removed = 0;
        long now = System.currentTimeMillis();
        synchronized (tokens) {
            for (Map.Entry<String, JQuickShareToken> entry
                    : new LinkedHashMap<String, JQuickShareToken>(tokens).entrySet()) {
                JQuickShareToken token = entry.getValue();
                if (token.isRevoked() || token.getExpiresAt() <= now) {
                    tokens.remove(entry.getKey());
                    removed++;
                }
            }
        }
        return removed;
    }

    public List<JQuickShareToken> list() {
        return Collections.unmodifiableList(new ArrayList<JQuickShareToken>(tokens.values()));
    }
}
