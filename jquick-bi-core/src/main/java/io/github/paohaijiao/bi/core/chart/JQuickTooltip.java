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
 * 图表提示框配置。
 *
 * <p>线程安全：构造完成后只读。</p>
 */
public class JQuickTooltip {

    private boolean visible = true;

    private String trigger;

    private String format;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickTooltip() {
    }

    /**
     * 返回提示框是否可见。
     *
     * @return 可见返回 true
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * 设置提示框是否可见。
     *
     * @param visible 是否可见
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * 返回触发方式。
     *
     * @return 触发方式
     */
    public String getTrigger() {
        return trigger;
    }

    /**
     * 设置触发方式。
     *
     * @param trigger 触发方式
     */
    public void setTrigger(String trigger) {
        this.trigger = trigger;
    }

    /**
     * 返回提示内容格式。
     *
     * @return 内容格式
     */
    public String getFormat() {
        return format;
    }

    /**
     * 设置提示内容格式。
     *
     * @param format 内容格式
     */
    public void setFormat(String format) {
        this.format = format;
    }
}
