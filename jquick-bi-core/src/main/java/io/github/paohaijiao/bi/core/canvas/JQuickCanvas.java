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
package io.github.paohaijiao.bi.core.canvas;

import java.util.Collection;
import java.util.Map;

/**
 * 画布。
 *
 * <p>线程安全：实现需保证并发编辑时版本号一致，冲突时拒绝覆盖。</p>
 */
public interface JQuickCanvas {

    /**
     * 返回画布唯一标识。
     *
     * @return 画布标识
     */
    String getId();

    /**
     * 返回画布名称。
     *
     * @return 画布名称
     */
    String getName();

    /**
     * 返回画布宽度。
     *
     * @return 宽度
     */
    int getWidth();

    /**
     * 返回画布高度。
     *
     * @return 高度
     */
    int getHeight();

    /**
     * 返回画布背景描述。
     *
     * @return 背景描述
     */
    String getBackground();

    /**
     * 返回主题引用标识。
     *
     * @return 主题引用
     */
    String getThemeRef();

    /**
     * 返回当前版本号。
     *
     * @return 版本号
     */
    long getVersion();

    /**
     * 返回发布状态。
     *
     * @return 发布状态
     */
    JQuickPublishStatus getPublishStatus();

    /**
     * 返回发布时间，Epoch 毫秒；未发布返回 0。
     *
     * @return 发布时间
     */
    long getPublishedAt();

    /**
     * 返回画布元信息。
     *
     * @return 只读元信息映射
     */
    Map<String, Object> getMetadata();

    /**
     * 返回全部元素的不可变视图。
     *
     * @return 元素集合
     */
    Collection<JQuickCanvasElement> getElements();

    /**
     * 按标识返回元素。
     *
     * @param id 元素标识
     * @return 元素，不存在返回 null
     */
    JQuickCanvasElement getElement(String id);

    /**
     * 添加元素。
     *
     * @param element 待添加元素
     */
    void addElement(JQuickCanvasElement element);

    /**
     * 移除元素。
     *
     * @param id 元素标识
     */
    void removeElement(String id);

    /**
     * 更新元素。
     *
     * @param element 元素
     */
    void updateElement(JQuickCanvasElement element);

    /**
     * 递增画布版本号。
     */
    void incrementVersion();
}
