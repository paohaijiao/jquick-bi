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
package io.github.paohaijiao.bi.core.query;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 数据源配置。凭据不明文保存，此处仅记录外部配置的引用标识。
 *
 * <p>线程安全：连接参数返回不可修改视图。</p>
 */
public class JQuickDataSourceConfig {

    private String id;

    private String name;

    private JQuickDataSourceType type;

    private String subType;

    private Map<String, Object> connectionParams = new LinkedHashMap<String, Object>();

    private String credentialRef;

    private boolean cacheEnabled;

    private boolean enabled = true;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickDataSourceConfig() {
    }

    /**
     * 返回数据源标识。
     *
     * @return 数据源标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置数据源标识。
     *
     * @param id 数据源标识，不可为空
     */
    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据源标识不能为空");
        }
        this.id = id;
    }

    /**
     * 返回数据源名称。
     *
     * @return 数据源名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置数据源名称。
     *
     * @param name 数据源名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回数据源大类。
     *
     * @return 数据源大类
     */
    public JQuickDataSourceType getType() {
        return type;
    }

    /**
     * 设置数据源大类。
     *
     * @param type 数据源大类，不可为 null
     */
    public void setType(JQuickDataSourceType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据源类型不能为 null");
        }
        this.type = type;
    }

    /**
     * 返回连接器子类型，例如 MySQL、CSV、REST。
     *
     * @return 连接器子类型
     */
    public String getSubType() {
        return subType;
    }

    /**
     * 设置连接器子类型。
     *
     * @param subType 连接器子类型
     */
    public void setSubType(String subType) {
        this.subType = subType;
    }

    /**
     * 返回连接参数的不可修改视图。
     *
     * @return 连接参数
     */
    public Map<String, Object> getConnectionParams() {
        return Collections.unmodifiableMap(connectionParams);
    }

    /**
     * 设置连接参数。
     *
     * @param connectionParams 连接参数，不可为 null
     */
    public void setConnectionParams(Map<String, Object> connectionParams) {
        if (connectionParams == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "连接参数不能为 null");
        }
        this.connectionParams = new LinkedHashMap<String, Object>(connectionParams);
    }

    /**
     * 返回凭据引用标识。
     *
     * @return 凭据引用标识
     */
    public String getCredentialRef() {
        return credentialRef;
    }

    /**
     * 设置凭据引用标识。
     *
     * @param credentialRef 凭据引用标识
     */
    public void setCredentialRef(String credentialRef) {
        this.credentialRef = credentialRef;
    }

    /**
     * 返回是否启用查询缓存。
     *
     * @return 启用缓存返回 true
     */
    public boolean isCacheEnabled() {
        return cacheEnabled;
    }

    /**
     * 设置是否启用查询缓存。
     *
     * @param cacheEnabled 是否启用缓存
     */
    public void setCacheEnabled(boolean cacheEnabled) {
        this.cacheEnabled = cacheEnabled;
    }

    /**
     * 返回数据源是否启用。
     *
     * @return 启用返回 true
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置数据源是否启用。
     *
     * @param enabled 是否启用
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
