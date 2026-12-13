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
 * 图表图例配置。
 *
 * <p>线程安全：构造完成后只读。</p>
 */
public class JQuickLegend {

    private boolean visible = true;

    private String position;

    private String orientation;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickLegend() {
    }

    /**
     * 返回图例是否可见。
     *
     * @return 可见返回 true
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * 设置图例是否可见。
     *
     * @param visible 是否可见
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * 返回图例位置。
     *
     * @return 图例位置
     */
    public String getPosition() {
        return position;
    }

    /**
     * 设置图例位置。
     *
     * @param position 图例位置
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * 返回图例排列方向。
     *
     * @return 排列方向
     */
    public String getOrientation() {
        return orientation;
    }

    /**
     * 设置图例排列方向。
     *
     * @param orientation 排列方向
     */
    public void setOrientation(String orientation) {
        this.orientation = orientation;
    }
}
