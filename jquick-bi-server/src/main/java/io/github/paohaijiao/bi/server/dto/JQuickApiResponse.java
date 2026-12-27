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
package io.github.paohaijiao.bi.server.dto;

import lombok.Data;

/**
 * 统一 API 响应包装。
 *
 * @param <T> 数据类型
 */
@Data
public class JQuickApiResponse<T> {

    private boolean success;

    private T data;

    private String code;

    private String message;

    private String traceId;

    public static <T> JQuickApiResponse<T> ok(T data, String traceId) {
        JQuickApiResponse<T> response = new JQuickApiResponse<T>();
        response.success = true;
        response.data = data;
        response.traceId = traceId;
        return response;
    }

    public static <T> JQuickApiResponse<T> fail(String code, String message, String traceId) {
        JQuickApiResponse<T> response = new JQuickApiResponse<T>();
        response.success = false;
        response.code = code;
        response.message = message;
        response.traceId = traceId;
        return response;
    }

}
