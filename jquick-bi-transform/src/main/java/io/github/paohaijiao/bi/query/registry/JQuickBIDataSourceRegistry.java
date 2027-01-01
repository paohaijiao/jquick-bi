/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.query.registry;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDataSourceMetadata;
import io.github.paohaijiao.bi.query.adapter.JQuickBIConnectorTypeResolver;
import io.github.paohaijiao.bi.query.plan.JQuickBIVariableRef;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 数据源注册中心。配置只保存凭据引用，不保存明文凭据。
 */
public class JQuickBIDataSourceRegistry {

    private final ConcurrentMap<String, JQuickDataSourceConfig> configs = new ConcurrentHashMap<String, JQuickDataSourceConfig>();

    private final List<JQuickBIConnectorAdapter> adapters;

    public JQuickBIDataSourceRegistry() {
        this(JQuickSpiRegistry.byPriority(JQuickBIConnectorAdapter.class));
    }

    public JQuickBIDataSourceRegistry(List<JQuickBIConnectorAdapter> adapters) {
        this.adapters = new ArrayList<JQuickBIConnectorAdapter>(adapters == null ? Collections.<JQuickBIConnectorAdapter>emptyList() : adapters);
    }

    public void register(JQuickDataSourceConfig config) {
        validate(config);
        configs.put(config.getId(), config);
    }

    public JQuickDataSourceConfig get(String id) {
        JQuickDataSourceConfig config = configs.get(id);
        if (config == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "数据源不存在: " + id);
        }
        if (!config.isEnabled()) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "数据源已禁用: " + id);
        }
        return config;
    }

    public JQuickDataSourceConfig find(String id) {
        return configs.get(id);
    }

    public void remove(String id) {
        configs.remove(id);
    }

    public List<JQuickDataSourceConfig> all() {
        return Collections.unmodifiableList(new ArrayList<JQuickDataSourceConfig>(configs.values()));
    }

    public List<JQuickBIConnectorAdapter> adapters() {
        return Collections.unmodifiableList(adapters);
    }

    public JQuickBIConnectorAdapter findAdapter(JQuickDataSourceConfig config) {
        for (JQuickBIConnectorAdapter adapter : adapters) {
            if (adapter.supports(config)) {
                return adapter;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.QUERY_EXECUTION_FAILED, "没有可用的连接器适配器: " + config.getId());
    }

    public JQuickBIDataSourceMetadata probe(String dataSourceId, JQuickBIContext context) {
        JQuickDataSourceConfig config = get(dataSourceId);
        return findAdapter(config).probe(config, context);
    }

    private static void validate(JQuickDataSourceConfig config) {
        if (config == null || config.getId() == null || config.getType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据源配置缺少标识或类型");
        }
        JQuickBIConnectorTypeResolver.resolve(config);
        for (Map.Entry<String, Object> entry : config.getConnectionParams().entrySet()) {
            String key = entry.getKey().toLowerCase();
            if (key.contains("password") || key.contains("secret") || key.contains("token") || "credential".equals(key)) {
                Object value = entry.getValue();
                boolean reference = value instanceof JQuickBIVariableRef
                        || (value instanceof String && String.valueOf(value).matches("\\{[^}]+\\}"));
                if (!reference) {
                    throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "连接参数不允许保存明文凭据: " + entry.getKey());
                }
            }
        }
    }
}
