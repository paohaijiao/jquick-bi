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
package io.github.paohaijiao.bi.query.cache;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 查询缓存键。租户、数据源、查询、变量与权限都参与计算，值使用摘要保存。
 * 请求级字段不参与计算，避免每次请求生成不同缓存键。
 */
public final class JQuickBIQueryCacheKey {

    private static final Set<String> REQUEST_SCOPED = new HashSet<String>(Arrays.asList("tenantId", "userId", "userName", "locale", "timeZone", "traceId", "credential"));

    private final String tenantHash;

    private final String dataSourceHash;

    private final String dataSetHash;

    private final String queryHash;

    private final String variableHash;

    private final String permissionHash;

    private JQuickBIQueryCacheKey(String tenantHash, String dataSourceHash, String dataSetHash, String queryHash, String variableHash, String permissionHash) {
        this.tenantHash = tenantHash;
        this.dataSourceHash = dataSourceHash;
        this.dataSetHash = dataSetHash;
        this.queryHash = queryHash;
        this.variableHash = variableHash;
        this.permissionHash = permissionHash;
    }

    public static JQuickBIQueryCacheKey create(String tenantId, String dataSourceId, String dataSetDefinitionId, String connectorQuery, Map<String, Object> variables, String permissionCanonical) {
        List<String> variableParts = new ArrayList<String>();
        if (variables != null) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                if (REQUEST_SCOPED.contains(entry.getKey())) {
                    continue;
                }
                variableParts.add(entry.getKey() + "=" + String.valueOf(entry.getValue()));
            }
        }
        Collections.sort(variableParts);
        return new JQuickBIQueryCacheKey(hash(tenantId), hash(dataSourceId), hash(dataSetDefinitionId), hash(connectorQuery), hash(join(variableParts, ";")), hash(permissionCanonical));
    }

    public static String hashOf(String value) {
        return hash(value);
    }

    public boolean matchesDataSource(String dataSourceId) {
        return dataSourceHash.equals(hash(dataSourceId));
    }

    public boolean matchesTenant(String tenantId) {
        return tenantHash.equals(hash(tenantId));
    }

    public boolean matchesDataSet(String dataSetDefinitionId) {
        return dataSetHash.equals(hash(dataSetDefinitionId));
    }

    @Override
    public String toString() {
        return "v1|t=" + tenantHash + "|d=" + dataSourceHash + "|s=" + dataSetHash
                + "|q=" + queryHash + "|v=" + variableHash + "|p=" + permissionHash;
    }

    private static String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte item : bytes) {
                String hex = Integer.toHexString(item & 0xff);
                if (hex.length() == 1) {
                    builder.append('0');
                }
                builder.append(hex);
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException error) {
            throw JQuickBIException.of(JQuickErrorCode.CACHE_UNAVAILABLE,
                    "缓存键摘要算法不可用");
        }
    }

    private static String join(List<String> parts, String separator) {
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(separator);
            }
            builder.append(part);
        }
        return builder.toString();
    }
}
