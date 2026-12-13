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

/**
 * 图表数据标签配置。
 *
 * <p>线程安全：构造完成后只读。</p>
 */
public class JQuickDataLabel {

    private boolean visible;

    private String position;

    private String format;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickDataLabel() {
    }

    /**
     * 返回数据标签是否可见。
     *
     * @return 可见返回 true
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * 设置数据标签是否可见。
     *
     * @param visible 是否可见
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * 返回标签位置。
     *
     * @return 标签位置
     */
    public String getPosition() {
        return position;
    }

    /**
     * 设置标签位置。
     *
     * @param position 标签位置
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * 返回标签格式。
     *
     * @return 标签格式
     */
    public String getFormat() {
        return format;
    }

    /**
     * 设置标签格式。
     *
     * @param format 标签格式
     */
    public void setFormat(String format) {
        this.format = format;
    }
}
