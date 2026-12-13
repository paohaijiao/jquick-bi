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

import io.github.paohaijiao.bi.core.auth.JQuickPrincipal;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * BI 执行上下文。承载租户、主体、语言、时区、追踪标识、超时预算与授权凭证。
 *
 * <p>线程安全：上下文为一次请求一份，构建完成后不再修改；若需传递变量，使用
 * {@link #withVariable(String, Object)} 生成副本。查询变量与授权判定均从同一上下文取值。</p>
 */
public class JQuickBIContext {

    private String tenantId;

    private String userId;

    private String userName;

    private String locale;

    private String timeZone;

    private String traceId;

    private long timeoutMillis;

    private JQuickPrincipal principal;

    private String credential;

    private Map<String, Object> variables = new LinkedHashMap<String, Object>();

    private Map<String, Object> attributes = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickBIContext() {
    }

    private JQuickBIContext(Builder builder) {
        this.tenantId = builder.tenantId;
        this.userId = builder.userId;
        this.userName = builder.userName;
        this.locale = builder.locale;
        this.timeZone = builder.timeZone;
        this.traceId = builder.traceId;
        this.timeoutMillis = builder.timeoutMillis;
        this.principal = builder.principal;
        this.credential = builder.credential;
        this.variables = new LinkedHashMap<String, Object>(builder.variables);
        this.attributes = new LinkedHashMap<String, Object>(builder.attributes);
    }

    /**
     * 创建上下文构建器。
     *
     * @return 构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 返回租户标识。
     *
     * @return 租户标识
     */
    public String getTenantId() {
        return tenantId;
    }

    /**
     * 设置租户标识。
     *
     * @param tenantId 租户标识
     */
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    /**
     * 返回用户标识。
     *
     * @return 用户标识
     */
    public String getUserId() {
        return userId;
    }

    /**
     * 设置用户标识。
     *
     * @param userId 用户标识
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * 返回用户名称。
     *
     * @return 用户名称
     */
    public String getUserName() {
        return userName;
    }

    /**
     * 设置用户名称。
     *
     * @param userName 用户名称
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * 返回语言标签。
     *
     * @return 语言标签
     */
    public String getLocale() {
        return locale;
    }

    /**
     * 设置语言标签。
     *
     * @param locale 语言标签
     */
    public void setLocale(String locale) {
        this.locale = locale;
    }

    /**
     * 返回时区标识。
     *
     * @return 时区标识
     */
    public String getTimeZone() {
        return timeZone;
    }

    /**
     * 设置时区标识。
     *
     * @param timeZone 时区标识
     */
    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    /**
     * 返回追踪标识。
     *
     * @return 追踪标识
     */
    public String getTraceId() {
        return traceId;
    }

    /**
     * 设置追踪标识。
     *
     * @param traceId 追踪标识
     */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /**
     * 返回查询超时预算，单位毫秒。
     *
     * @return 超时预算
     */
    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    /**
     * 设置查询超时预算。
     *
     * @param timeoutMillis 超时预算，单位毫秒，需大于 0
     */
    public void setTimeoutMillis(long timeoutMillis) {
        if (timeoutMillis <= 0) {
            throw new IllegalArgumentException("超时预算必须大于 0");
        }
        this.timeoutMillis = timeoutMillis;
    }

    /**
     * 返回授权主体。
     *
     * @return 授权主体，可能为 null
     */
    public JQuickPrincipal getPrincipal() {
        return principal;
    }

    /**
     * 设置授权主体。
     *
     * @param principal 授权主体
     */
    public void setPrincipal(JQuickPrincipal principal) {
        this.principal = principal;
    }

    /**
     * 返回授权凭证引用。凭证值不参与日志输出。
     *
     * @return 凭证引用
     */
    public String getCredential() {
        return credential;
    }

    /**
     * 设置授权凭证引用。
     *
     * @param credential 凭证引用
     */
    public void setCredential(String credential) {
        this.credential = credential;
    }

    /**
     * 返回查询变量映射的不可修改视图。
     *
     * @return 查询变量
     */
    public Map<String, Object> getVariables() {
        return Collections.unmodifiableMap(variables);
    }

    /**
     * 设置查询变量。
     *
     * @param variables 查询变量，不可为 null
     */
    public void setVariables(Map<String, Object> variables) {
        if (variables == null) {
            throw new IllegalArgumentException("查询变量不能为 null");
        }
        this.variables = new LinkedHashMap<String, Object>(variables);
    }

    /**
     * 返回附加属性映射的不可修改视图。
     *
     * @return 附加属性
     */
    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * 设置附加属性。
     *
     * @param attributes 附加属性，不可为 null
     */
    public void setAttributes(Map<String, Object> attributes) {
        if (attributes == null) {
            throw new IllegalArgumentException("附加属性不能为 null");
        }
        this.attributes = new LinkedHashMap<String, Object>(attributes);
    }

    /**
     * 返回单个查询变量。
     *
     * @param name 变量名
     * @return 变量值，不存在返回 null
     */
    public Object getVariable(String name) {
        return variables.get(name);
    }

    /**
     * 返回单个附加属性。
     *
     * @param name 属性名
     * @return 属性值，不存在返回 null
     */
    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    /**
     * 生成附带一个查询变量的新上下文，原上下文不变。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 新上下文
     */
    public JQuickBIContext withVariable(String name, Object value) {
        JQuickBIContext copy = new JQuickBIContext();
        copy.tenantId = tenantId;
        copy.userId = userId;
        copy.userName = userName;
        copy.locale = locale;
        copy.timeZone = timeZone;
        copy.traceId = traceId;
        copy.timeoutMillis = timeoutMillis;
        copy.principal = principal;
        copy.credential = credential;
        copy.variables = new LinkedHashMap<String, Object>(variables);
        copy.variables.put(name, value);
        copy.attributes = new LinkedHashMap<String, Object>(attributes);
        return copy;
    }

    /**
     * BI 上下文构建器。
     */
    public static final class Builder {

        private String tenantId;
        private String userId;
        private String userName;
        private String locale = "zh_CN";
        private String timeZone = "Asia/Shanghai";
        private String traceId = UUID.randomUUID().toString();
        private long timeoutMillis = 30000L;
        private JQuickPrincipal principal;
        private String credential;
        private Map<String, Object> variables = new LinkedHashMap<String, Object>();
        private Map<String, Object> attributes = new LinkedHashMap<String, Object>();

        private Builder() {
        }

        /**
         * 设置租户标识。
         *
         * @param tenantId 租户标识
         * @return 构建器
         */
        public Builder tenantId(String tenantId) {
            this.tenantId = tenantId;
            return this;
        }

        /**
         * 设置用户标识。
         *
         * @param userId 用户标识
         * @return 构建器
         */
        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        /**
         * 设置用户名称。
         *
         * @param userName 用户名称
         * @return 构建器
         */
        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        /**
         * 设置语言标签。
         *
         * @param locale 语言标签
         * @return 构建器
         */
        public Builder locale(String locale) {
            this.locale = locale;
            return this;
        }

        /**
         * 设置时区标识。
         *
         * @param timeZone 时区标识
         * @return 构建器
         */
        public Builder timeZone(String timeZone) {
            this.timeZone = timeZone;
            return this;
        }

        /**
         * 设置追踪标识。
         *
         * @param traceId 追踪标识
         * @return 构建器
         */
        public Builder traceId(String traceId) {
            this.traceId = traceId;
            return this;
        }

        /**
         * 设置超时预算。
         *
         * @param timeoutMillis 超时预算，单位毫秒
         * @return 构建器
         */
        public Builder timeoutMillis(long timeoutMillis) {
            if (timeoutMillis <= 0) {
                throw new IllegalArgumentException("超时预算必须大于 0");
            }
            this.timeoutMillis = timeoutMillis;
            return this;
        }

        /**
         * 设置授权主体。
         *
         * @param principal 授权主体
         * @return 构建器
         */
        public Builder principal(JQuickPrincipal principal) {
            this.principal = principal;
            return this;
        }

        /**
         * 设置授权凭证引用。
         *
         * @param credential 凭证引用
         * @return 构建器
         */
        public Builder credential(String credential) {
            this.credential = credential;
            return this;
        }

        /**
         * 批量设置查询变量。
         *
         * @param variables 查询变量
         * @return 构建器
         */
        public Builder variables(Map<String, Object> variables) {
            if (variables == null) {
                throw new IllegalArgumentException("查询变量不能为 null");
            }
            this.variables = new LinkedHashMap<String, Object>(variables);
            return this;
        }

        /**
         * 批量设置附加属性。
         *
         * @param attributes 附加属性
         * @return 构建器
         */
        public Builder attributes(Map<String, Object> attributes) {
            if (attributes == null) {
                throw new IllegalArgumentException("附加属性不能为 null");
            }
            this.attributes = new LinkedHashMap<String, Object>(attributes);
            return this;
        }

        /**
         * 构建不可变上下文。
         *
         * @return BI 上下文
         */
        public JQuickBIContext build() {
            return new JQuickBIContext(this);
        }
    }
}
