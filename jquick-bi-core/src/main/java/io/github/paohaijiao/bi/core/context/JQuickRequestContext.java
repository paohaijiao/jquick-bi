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
import lombok.Data;
/**
 * 单次请求上下文。携带请求级追踪信息并引用 BI 执行上下文。
 *
 * <p>线程安全：请求内单线程持有，构建完成后不修改。</p>
 */
@Data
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
     * 返回请求已耗时，单位毫秒。
     *
     * @return 已耗时
     */
    public long elapsedMillis() {
        return System.currentTimeMillis() - startTimeMillis;
    }
}
