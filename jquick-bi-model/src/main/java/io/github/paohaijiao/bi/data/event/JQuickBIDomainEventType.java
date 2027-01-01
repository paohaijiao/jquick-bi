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

import lombok.Getter;

/**
 * 画布领域事件类型。
 */
public enum JQuickBIDomainEventType {

    ELEMENT_ADDED("canvas.element.added"),

    ELEMENT_REMOVED("canvas.element.removed"),

    ELEMENT_MOVED("canvas.element.moved"),

    ELEMENT_RESIZED("canvas.element.resized"),

    ELEMENT_PROPERTY_CHANGED("canvas.element.property-changed"),

    ELEMENT_GROUPED("canvas.element.grouped"),

    ELEMENT_UNGROUPED("canvas.element.ungrouped"),

    CANVAS_PUBLISHED("canvas.published"),

    CANVAS_ARCHIVED("canvas.archived"),

    CANVAS_ROLLED_BACK("canvas.rolled-back");


    @Getter
    private final String value;

    JQuickBIDomainEventType(String value) {
        this.value = value;
    }

}
