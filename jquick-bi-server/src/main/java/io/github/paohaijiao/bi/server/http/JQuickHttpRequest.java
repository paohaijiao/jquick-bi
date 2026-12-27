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
package io.github.paohaijiao.bi.server.http;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.context.JQuickRequestContext;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 与具体 HTTP 容器解耦的请求表示。
 */
@Data
public class JQuickHttpRequest {

    private final Map<String, String> headers = new LinkedHashMap<String, String>();

    private final Map<String, String> query = new LinkedHashMap<String, String>();

    private final Map<String, Object> attributes = new LinkedHashMap<String, Object>();

    private String method;

    private String uri;

    private String path;

    private byte[] body = new byte[0];

    private JQuickBIContext biContext;

    private JQuickRequestContext requestContext;

    private String sessionId;

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    public Map<String, String> getHeaders() {
        return Collections.unmodifiableMap(headers);
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers.clear();
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                this.headers.put(lower(entry.getKey()), entry.getValue());
            }
        }
    }

    public String header(String name) {
        return headers.get(lower(name));
    }

    public Map<String, String> getQuery() {
        return Collections.unmodifiableMap(query);
    }

    public void setQuery(Map<String, String> query) {
        this.query.clear();
        if (query != null) {
            this.query.putAll(query);
        }
    }

    public String param(String name) {
        return query.get(name);
    }

    public byte[] getBody() {
        return body == null ? new byte[0] : body.clone();
    }

    public void setBody(byte[] body) {
        this.body = body == null ? new byte[0] : body.clone();
    }

    /**
     * 从 Cookie 头读取指定 Cookie。
     */
    public String cookie(String name) {
        String cookieHeader = header("cookie");
        if (cookieHeader == null || name == null) {
            return null;
        }
        for (String part : cookieHeader.split(";")) {
            String[] pair = part.trim().split("=", 2);
            if (pair.length == 2 && name.equals(pair[0].trim())) {
                return pair[1].trim();
            }
        }
        return null;
    }
}
