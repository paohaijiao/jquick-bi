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
package io.github.paohaijiao.bi.core.spi;

import com.github.paohaijiao.spi.JQuickServiceLoader;
import com.github.paohaijiao.spi.ServiceLoader;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * SPI 查找入口。统一委托给 javelin-core 的加载器，不在本项目内实现扩展加载逻辑。
 *
 * <p>线程安全：底层加载器维护线程安全缓存，本类为无状态静态门面。</p>
 */
public final class JQuickSpiRegistry {

    private JQuickSpiRegistry() {
    }

    /**
     * 按 SPI 类型加载全部实现。
     *
     * @param spiType SPI 接口类型
     * @param <T>     SPI 类型
     * @return 实现清单
     */
    public static <T> List<T> all(Class<T> spiType) {
        return ServiceLoader.loadServices(spiType);
    }

    /**
     * 按优先级加载实现，数值越小越靠前。
     *
     * @param spiType SPI 接口类型
     * @param <T>     SPI 类型
     * @return 排序后的实现清单
     */
    public static <T> List<T> byPriority(Class<T> spiType) {
        return ServiceLoader.loadServicesByPriority(spiType);
    }

    /**
     * 取优先级最高的实现。
     *
     * @param spiType SPI 接口类型
     * @param <T>     SPI 类型
     * @return 最高优先级实现
     */
    public static <T> Optional<T> highest(Class<T> spiType) {
        return ServiceLoader.getHighestPriorityService(spiType);
    }

    /**
     * 按条件取优先级最高的实现。
     *
     * @param spiType SPI 接口类型
     * @param filter  条件
     * @param <T>     SPI 类型
     * @return 匹配的最高优先级实现
     */
    public static <T> Optional<T> highest(Class<T> spiType, Predicate<T> filter) {
        return ServiceLoader.getHighestPriorityService(spiType, filter);
    }

    /**
     * 按条件过滤实现。
     *
     * @param spiType   SPI 接口类型
     * @param condition 过滤条件
     * @param <T>       SPI 类型
     * @return 匹配的实现清单
     */
    public static <T> List<T> filtered(Class<T> spiType, Predicate<T> condition) {
        return JQuickServiceLoader.loadServicesConditional(spiType, condition);
    }

    /**
     * 加载全部可用实现。
     *
     * @param spiType SPI 接口类型
     * @param <T>     SPI 类型
     * @return 可用实现清单
     */
    public static <T> List<T> available(Class<T> spiType) {
        return JQuickServiceLoader.loadAvailableServices(spiType);
    }

    /**
     * 清除指定 SPI 的加载缓存，使注册变更生效。
     *
     * @param spiType SPI 接口类型
     * @param <T>     SPI 类型
     */
    public static <T> void reload(Class<T> spiType) {
        ServiceLoader.reload(spiType);
    }
}
