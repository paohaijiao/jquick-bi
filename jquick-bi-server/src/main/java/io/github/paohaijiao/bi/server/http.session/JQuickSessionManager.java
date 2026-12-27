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
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 基于 Cookie 的会话管理。登录成功后轮换会话标识，防止会话固定。
 */
public class JQuickSessionManager {

    private final int timeoutSeconds;

    private final Map<String, JQuickBISession> sessions = Collections.synchronizedMap(new LinkedHashMap<String, JQuickBISession>());

    public JQuickSessionManager(int timeoutSeconds) {
        if (timeoutSeconds <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "会话超时必须大于 0");
        }
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * 创建匿名会话。
     *
     * @return 新会话
     */
    public JQuickBISession create() {
        return create(null);
    }

    private JQuickBISession create(JQuickPrincipal principal) {
        long now = System.currentTimeMillis();
        JQuickBISession session = new JQuickBISession(UUID.randomUUID().toString(), principal, now, now + timeoutSeconds * 1000L, UUID.randomUUID().toString(), Collections.<String, Object>emptyMap());
        sessions.put(session.getId(), session);
        return session;
    }

    /**
     * 读取有效会话，过期会话会被移除。
     *
     * @param id 会话标识
     * @return 有效会话，不存在返回 null
     */
    public JQuickBISession get(String id) {
        if (id == null) {
            return null;
        }
        JQuickBISession session = sessions.get(id);
        if (session == null) {
            return null;
        }
        if (session.getExpiresAt() <= System.currentTimeMillis()) {
            sessions.remove(id);
            return null;
        }
        return session;
    }

    /**
     * 登录成功后轮换会话标识与 CSRF 令牌。
     *
     * @param previousId 原会话标识
     * @param principal  授权主体
     * @return 新会话
     */
    public JQuickBISession authenticate(String previousId, JQuickPrincipal principal) {
        if (principal == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "授权主体不能为空");
        }
        if (previousId != null) {
            sessions.remove(previousId);
        }
        return create(principal);
    }

    public void destroy(String id) {
        if (id != null) {
            sessions.remove(id);
        }
    }

    /**
     * 回收全部过期会话。
     *
     * @return 回收数量
     */
    public int purgeExpired() {
        int removed = 0;
        long now = System.currentTimeMillis();
        synchronized (sessions) {
            for (Map.Entry<String, JQuickBISession> entry
                    : new LinkedHashMap<String, JQuickBISession>(sessions).entrySet()) {
                if (entry.getValue().getExpiresAt() <= now) {
                    sessions.remove(entry.getKey());
                    removed++;
                }
            }
        }
        return removed;
    }

    public int size() {
        return sessions.size();
    }
}
