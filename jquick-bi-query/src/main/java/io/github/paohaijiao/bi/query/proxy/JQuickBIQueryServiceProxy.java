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
package io.github.paohaijiao.bi.query.proxy;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;
import io.github.paohaijiao.bi.query.exec.JQuickBIQueryExecutor;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 把常用查询注册为只读 Service 接口，底层仍通过查询执行 SPI 调用。
 */
public final class JQuickBIQueryServiceProxy {

    private JQuickBIQueryServiceProxy() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T create(Class<T> serviceInterface, JQuickBIQueryExecutor executor, JQuickBIContext context) {
        if (serviceInterface == null || !serviceInterface.isInterface()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "查询 Service 必须是接口");
        }
        if (executor == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "执行器与上下文不能为空");
        }
        InvocationHandler handler = (proxy, method, args) -> {
            if ("toString".equals(method.getName()) && method.getParameterCount() == 0) {
                return "JQuickBIQueryService(" + serviceInterface.getName() + ")";
            }
            if ("hashCode".equals(method.getName()) && method.getParameterCount() == 0) {
                return System.identityHashCode(proxy);
            }
            if ("equals".equals(method.getName()) && method.getParameterCount() == 1) {
                return proxy == args[0];
            }
            if (!JQuickBIDataSet.class.isAssignableFrom(method.getReturnType()) || args == null || args.length != 1 || !(args[0] instanceof JQuickQueryRequest)) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "查询 Service 方法必须接收 JQuickQueryRequest 并返回 JQuickBIDataSet");
            }
            return executor.execute((JQuickQueryRequest) args[0], context);
        };
        return (T) Proxy.newProxyInstance(serviceInterface.getClassLoader(), new Class<?>[]{serviceInterface}, handler);
    }
}
