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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import lombok.Data;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 与具体 HTTP 容器解耦的响应表示。
 */
@Data
public class JQuickHttpResponse {

    private final Map<String, String> headers = new LinkedHashMap<String, String>();

    private int status = 200;

    private byte[] body = new byte[0];

    public static JQuickHttpResponse text(int status, String content) {
        JQuickHttpResponse response = new JQuickHttpResponse();
        response.status = status;
        response.header("Content-Type", "text/plain; charset=UTF-8");
        response.body = content == null ? new byte[0] : content.getBytes(StandardCharsets.UTF_8);
        return response;
    }

    public static JQuickHttpResponse html(int status, String content) {
        JQuickHttpResponse response = text(status, content);
        response.header("Content-Type", "text/html; charset=UTF-8");
        return response;
    }

    public static JQuickHttpResponse json(int status, Object value) {
        JQuickHttpResponse response = text(status, JQuickJsonUtils.toJson(value));
        response.header("Content-Type", "application/json; charset=UTF-8");
        return response;
    }

    public static JQuickHttpResponse error(int status, String code, String message) {
        Map<String, Object> error = new LinkedHashMap<String, Object>();
        error.put("success", Boolean.FALSE);
        error.put("code", code);
        error.put("message", message == null ? "" : message);
        return json(status, error);
    }

    public static JQuickHttpResponse of(JQuickBIException failure) {
        int status = failure.getErrorCode() == JQuickErrorCode.PARAM_REQUIRED
                || failure.getErrorCode() == JQuickErrorCode.PARAM_INVALID
                || failure.getErrorCode() == JQuickErrorCode.AUTH_FAILED
                || failure.getErrorCode() == JQuickErrorCode.PERMISSION_DENIED
                ? 400 : 500;
        return error(status, failure.getErrorCode().getCode(), failure.getMessage());
    }

    public void setStatus(int status) {
        if (status < 100 || status > 599) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "HTTP 状态码非法: " + status);
        }
        this.status = status;
    }

    public Map<String, String> getHeaders() {
        return Collections.unmodifiableMap(headers);
    }

    public JQuickHttpResponse header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    public byte[] getBody() {
        return body == null ? new byte[0] : body.clone();
    }

    public void setBody(byte[] body) {
        this.body = body == null ? new byte[0] : body.clone();
    }

    public String bodyAsString() {
        return new String(getBody(), StandardCharsets.UTF_8);
    }
}
