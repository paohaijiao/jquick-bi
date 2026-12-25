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
package io.github.paohaijiao.bi.core.chart.example.chart;

import io.github.paohaijiao.bi.core.chart.spi.JQuickSpi;

/**
 * 第三方包中的扩展：默认扫描范围之外，需通过系统属性 jquick.bi.chart.spi.packages 显式纳入。
 */
@JQuickSpi(name = "ExternalWidget", order = 30, type = "external-widget", description = "额外扫描包中的扩展图表")
public class ExternalWidgetSpi {
}
