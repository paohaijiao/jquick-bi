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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentCodec;
import io.github.paohaijiao.bi.store.storage.JQuickStoreKeys;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 用户、角色与会话的持久化仓储。全部数据经 JQuickStorage 落到当前后端。
 */
public final class JQuickAuthRepository {

    public static final String USER_NAMESPACE = "auth.user";

    public static final String ROLE_NAMESPACE = "auth.role";

    public static final String SESSION_NAMESPACE = "auth.session";

    private final JQuickStorage storage;

    /**
     * 创建仓储。
     */
    public JQuickAuthRepository(JQuickStorage storage) {
        if (storage == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "鉴权存储不能为 null");
        }
        this.storage = storage;
    }

    /**
     * 保存用户。
     */
    public void saveUser(JQuickBIUser user) {
        if (user == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "用户不能为 null");
        }
        JQuickStoreKeys.validate(user.getUsername(), "登录名");
        if (!JQuickPasswordHasher.isHashed(user.getPasswordHash())) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_FAILED, "用户密码未生成散列值");
        }
        storage.save(USER_NAMESPACE, user.getUsername(), JQuickDocumentCodec.toDocument(user));
    }

    /**
     * 按登录名查找用户。
     */
    public JQuickBIUser findUser(String username) {
        JQuickStoreKeys.validate(username, "登录名");
        return decodeUser(storage.load(USER_NAMESPACE, username));
    }

    /**
     * 列出全部登录名
     */
    public List<String> listUsers() {
        return Collections.unmodifiableList(new ArrayList<String>(storage.list(USER_NAMESPACE)));
    }

    /**
     * 保存角色
     */
    public void saveRole(JQuickBIRole role) {
        if (role == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "角色不能为 null");
        }
        JQuickStoreKeys.validate(role.getId(), "角色标识");
        storage.save(ROLE_NAMESPACE, role.getId(), JQuickDocumentCodec.toDocument(role));
    }

    /**
     * 按标识查找角色
     */
    public JQuickBIRole findRole(String roleId) {
        JQuickStoreKeys.validate(roleId, "角色标识");
        Map<String, Object> document = storage.load(ROLE_NAMESPACE, roleId);
        return document == null ? null : JQuickDocumentCodec.fromDocument(document, JQuickBIRole.class);
    }

    /**
     * 保存会话
     */
    public void saveSession(JQuickBISession session) {
        if (session == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "会话不能为 null");
        }
        JQuickStoreKeys.validate(session.getId(), "会话标识");
        storage.save(SESSION_NAMESPACE, session.getId(), JQuickDocumentCodec.toDocument(session));
    }

    /**
     * 按令牌读取会话并重新绑定主体
     */
    public JQuickBISession findSession(String token) {
        JQuickStoreKeys.validate(token, "会话令牌");
        Map<String, Object> document = storage.load(SESSION_NAMESPACE, token);
        if (document == null) {
            return null;
        }
        JQuickBISession session = JQuickDocumentCodec.fromDocument(document, JQuickBISession.class);
        JQuickBIUser user = findUser(session.getUsername());
        session.bindPrincipal(user);
        return session;
    }

    /**
     * 删除会话
     */
    public void deleteSession(String token) {
        JQuickStoreKeys.validate(token, "会话令牌");
        storage.delete(SESSION_NAMESPACE, token);
    }

    /**
     * 列出会话令牌
     */
    public List<String> listSessions() {
        return Collections.unmodifiableList(new ArrayList<String>(storage.list(SESSION_NAMESPACE)));
    }

    private JQuickBIUser decodeUser(Map<String, Object> document) {
        return document == null ? null : JQuickDocumentCodec.fromDocument(document, JQuickBIUser.class);
    }
}
