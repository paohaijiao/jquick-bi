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

import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;

/**
 * 图表坐标轴配置。
 *
 * <p>线程安全：构造完成后只读；由图表对象持有不可变视图。</p>
 */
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

    /**
     * 返回轴名称。
     *
     * @return 轴名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置轴名称。
     *
     * @param name 轴名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回轴类型，例如 category、value、time。
     *
     * @return 轴类型
     */
    public String getType() {
        return type;
    }

    /**
     * 设置轴类型。
     *
     * @param type 轴类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 返回轴位置，例如 bottom、left。
     *
     * @return 轴位置
     */
    public String getPosition() {
        return position;
    }

    /**
     * 设置轴位置。
     *
     * @param position 轴位置
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * 返回刻度格式。
     *
     * @return 刻度格式
     */
    public String getFormat() {
        return format;
    }

    /**
     * 设置刻度格式。
     *
     * @param format 刻度格式
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * 返回轴是否可见。
     *
     * @return 可见返回 true
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * 设置轴是否可见。
     *
     * @param visible 是否可见
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * 返回轴绑定的字段元数据。
     *
     * @return 字段元数据
     */
    public JQuickFieldMeta getField() {
        return field;
    }

    /**
     * 设置轴绑定的字段元数据。
     *
     * @param field 字段元数据
     */
    public void setField(JQuickFieldMeta field) {
        this.field = field;
    }
}
