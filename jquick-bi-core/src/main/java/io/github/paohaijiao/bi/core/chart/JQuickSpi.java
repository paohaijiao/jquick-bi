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
package io.github.paohaijiao.bi.core.chart;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 图表类型 SPI 声明，用于把自定义图表类型接入看板内核。
 *
 * </pre>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface JQuickSpi {

    /**
     * 类型显示名称。
     *
     * @return 名称
     */
    String name();

    /**
     * 加载顺序，数值越小越优先。
     *
     * @return 顺序
     */
    int order() default 0;

    /**
     * 字符串类型标识，作为注册与查找的主键。
     *
     * @return 类型标识
     */
    String type();

    /**
     * 描述信息，仅用于诊断与文档。
     *
     * @return 描述
     */
    String description() default "";
}
