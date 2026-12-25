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
package io.github.paohaijiao.bi.core.chart.config;

import lombok.Data;

/**
 * 图表图例配置。
 *
 * <p>线程安全：构造完成后只读。</p>
 */
@Data
public class JQuickLegend {

    private boolean visible = true;

    private String position;

    private String orientation;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickLegend() {
    }

}
