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
package io.github.paohaijiao.bi.server;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.server.config.JQuickServerConfig;
import io.github.paohaijiao.bi.server.http.JQuickHttpRequest;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 服务端测试构造工具。
 */
public final class JQuickBITestSupport {

    private JQuickBITestSupport() {
    }

    public static Map<String, Object> map(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }

    public static JQuickServerConfig config(String contextPath) {
        return JQuickServerConfig.fromMap(map(
                "port", 18080,
                "contextPath", contextPath,
                "sourceCodeUrl", "https://example.test/src"));
    }

    public static JQuickBIContext context() {
        return JQuickBIContext.builder()
                .tenantId("tenant-1")
                .userId("user-1")
                .locale("zh_CN")
                .build();
    }

    public static JQuickHttpRequest request(String method, String uri) {
        JQuickHttpRequest request = new JQuickHttpRequest();
        request.setMethod(method);
        request.setUri(uri);
        request.setPath(uri);
        request.setBiContext(context());
        return request;
    }
}
