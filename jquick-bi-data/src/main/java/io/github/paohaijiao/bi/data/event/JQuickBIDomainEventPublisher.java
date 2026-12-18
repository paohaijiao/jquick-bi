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
package io.github.paohaijiao.bi.data.event;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.event.JQuickDomainEvent;
import io.github.paohaijiao.bi.core.event.JQuickDomainEventListener;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;

import java.util.Collection;
import java.util.List;

/**
 * 画布领域事件发布器。按 SPI 优先级分发给已注册监听器。
 */
public class JQuickBIDomainEventPublisher {

    /**
     * 返回按优先级排序的监听器清单。
     *
     * @return 监听器清单
     */
    public List<JQuickDomainEventListener> listeners() {
        return JQuickSpiRegistry.byPriority(JQuickDomainEventListener.class);
    }

    /**
     * 发布单个领域事件。
     *
     * @param event 领域事件
     * @return 实际处理该事件的监听器数量
     */
    public int publish(JQuickDomainEvent event) {
        if (event == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "领域事件不能为 null");
        }
        int handled = 0;
        for (JQuickDomainEventListener listener : listeners()) {
            if (listener.supports(event.getEventType())) {
                listener.onEvent(event);
                handled++;
            }
        }
        return handled;
    }

    /**
     * 批量发布领域事件。
     *
     * @param events 领域事件清单
     * @return 实际处理次数
     */
    public int publishAll(Collection<JQuickDomainEvent> events) {
        if (events == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "领域事件清单不能为 null");
        }
        int handled = 0;
        for (JQuickDomainEvent event : events) {
            handled += publish(event);
        }
        return handled;
    }

    /**
     * 发布画布中暂存的领域事件并清空暂存区。
     *
     * @param canvas 画布
     * @return 实际处理次数
     */
    public int publishPending(JQuickCanvas canvas) {
        if (!(canvas instanceof JQuickBICanvas)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "仅支持数据模块的画布实现");
        }
        return publishAll(((JQuickBICanvas) canvas).drainEvents());
    }
}
