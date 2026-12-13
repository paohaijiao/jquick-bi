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
package io.github.paohaijiao.bi.core.context;

import java.util.UUID;

/**
 * 单次请求上下文。携带请求级追踪信息并引用 BI 执行上下文。
 *
 * <p>线程安全：请求内单线程持有，构建完成后不修改。</p>
 */
public class JQuickRequestContext {

    private String requestId;

    private String path;

    private String method;

    private String clientIp;

    private String sessionId;

    private String csrfToken;

    private long startTimeMillis;

    private JQuickBIContext biContext;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickRequestContext() {
        this.requestId = UUID.randomUUID().toString();
        this.startTimeMillis = System.currentTimeMillis();
    }

    /**
     * 返回请求标识。
     *
     * @return 请求标识
     */
    public String getRequestId() {
        return requestId;
    }

    /**
     * 设置请求标识。
     *
     * @param requestId 请求标识
     */
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    /**
     * 返回请求路径。
     *
     * @return 请求路径
     */
    public String getPath() {
        return path;
    }

    /**
     * 设置请求路径。
     *
     * @param path 请求路径
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 返回请求方法。
     *
     * @return 请求方法
     */
    public String getMethod() {
        return method;
    }

    /**
     * 设置请求方法。
     *
     * @param method 请求方法
     */
    public void setMethod(String method) {
        this.method = method;
    }

    /**
     * 返回客户端地址。
     *
     * @return 客户端地址
     */
    public String getClientIp() {
        return clientIp;
    }

    /**
     * 设置客户端地址。
     *
     * @param clientIp 客户端地址
     */
    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    /**
     * 返回会话标识。
     *
     * @return 会话标识
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * 设置会话标识。
     *
     * @param sessionId 会话标识
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * 返回 CSRF 令牌引用。
     *
     * @return CSRF 令牌引用
     */
    public String getCsrfToken() {
        return csrfToken;
    }

    /**
     * 设置 CSRF 令牌引用。
     *
     * @param csrfToken CSRF 令牌引用
     */
    public void setCsrfToken(String csrfToken) {
        this.csrfToken = csrfToken;
    }

    /**
     * 返回请求开始时间，Epoch 毫秒。
     *
     * @return 请求开始时间
     */
    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    /**
     * 设置请求开始时间。
     *
     * @param startTimeMillis 请求开始时间
     */
    public void setStartTimeMillis(long startTimeMillis) {
        this.startTimeMillis = startTimeMillis;
    }

    /**
     * 返回关联的 BI 执行上下文。
     *
     * @return BI 执行上下文
     */
    public JQuickBIContext getBiContext() {
        return biContext;
    }

    /**
     * 设置关联的 BI 执行上下文。
     *
     * @param biContext BI 执行上下文
     */
    public void setBiContext(JQuickBIContext biContext) {
        this.biContext = biContext;
    }

    /**
     * 返回请求已耗时，单位毫秒。
     *
     * @return 已耗时
     */
    public long elapsedMillis() {
        return System.currentTimeMillis() - startTimeMillis;
    }
}
