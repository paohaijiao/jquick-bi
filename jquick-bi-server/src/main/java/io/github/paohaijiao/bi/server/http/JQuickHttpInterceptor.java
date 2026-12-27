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

/**
 * 请求处理链拦截器。
 */
public interface JQuickHttpInterceptor {

    /**
     * 前置处理。返回非 null 响应时直接短路，不再调用后续处理器。
     *
     * @param request 请求
     * @return 短路响应，继续处理返回 null
     */
    JQuickHttpResponse before(JQuickHttpRequest request);

    /**
     * 后置处理。
     *
     * @param request  请求
     * @param response 响应
     */
    void after(JQuickHttpRequest request, JQuickHttpResponse response);
}
