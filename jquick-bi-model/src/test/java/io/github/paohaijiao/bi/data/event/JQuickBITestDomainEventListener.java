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

import io.github.paohaijiao.bi.core.event.JQuickDomainEvent;
import io.github.paohaijiao.bi.core.event.JQuickDomainEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 测试中经 SPI 注册的领域事件监听器。
 */
public class JQuickBITestDomainEventListener implements JQuickDomainEventListener {

    public static final List<JQuickDomainEvent> RECEIVED =
            Collections.synchronizedList(new ArrayList<JQuickDomainEvent>());

    @Override
    public boolean supports(String eventType) {
        return eventType != null && eventType.startsWith("canvas.");
    }

    @Override
    public void onEvent(JQuickDomainEvent event) {
        RECEIVED.add(event);
    }
}
