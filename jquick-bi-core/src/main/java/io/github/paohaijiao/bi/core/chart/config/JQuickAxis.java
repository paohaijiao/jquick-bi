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

import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import lombok.Data;

/**
 * 图表坐标轴配置。
 *
 * <p>线程安全：构造完成后只读；由图表对象持有不可变视图。</p>
 */
@Data
public class JQuickAxis {

    private String name;

    private String type;

    private String position;

    private String format;

    private boolean visible = true;

    private JQuickFieldMeta field;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickAxis() {
    }

}
