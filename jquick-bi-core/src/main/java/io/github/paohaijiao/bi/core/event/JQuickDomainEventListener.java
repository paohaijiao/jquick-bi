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
package io.github.paohaijiao.bi.core.event;

/**
 * 领域事件监听 SPI。经加载器按优先级注册，新增订阅方无需改动事件发布方。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickDomainEventListener {

    /**
     * 判断是否处理指定事件类型。默认处理全部事件。
     *
     * @param eventType 事件类型
     * @return 处理返回 true
     */
    default boolean supports(String eventType) {
        return eventType != null;
    }

    /**
     * 处理领域事件。
     *
     * @param event 领域事件，不可为 null
     */
    void onEvent(JQuickDomainEvent event);
}
