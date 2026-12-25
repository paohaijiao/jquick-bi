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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 图表数据序列。序列数据由数据绑定映射得到，不在本类型内计算指标。
 *
 * <p>线程安全：数据清单返回不可变视图。</p>
 */
@Data
public class JQuickSeries {

    private String name;

    private String type;

    private String group;

    private String color;

    private List<Object> data = new ArrayList<Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickSeries() {
    }

    /**
     * 返回序列数据的不可变视图。
     *
     * @return 数据清单
     */
    public List<Object> getData() {
        return Collections.unmodifiableList(data);
    }

    /**
     * 设置序列数据。
     *
     * @param data 数据清单，不可为 null
     */
    public void setData(List<Object> data) {
        if (data == null) {
            throw new IllegalArgumentException("序列数据不能为 null");
        }
        this.data = new ArrayList<Object>(data);
    }
}
