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
package io.github.paohaijiao.bi.designer.placement;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.layout.JQuickLayout;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 放置校验入口。吸附、边界与重叠判断全部委托给 core 的布局策略实现。
 *
 * <p>线程安全：静态入口，不持有可变共享状态。</p>
 */
public final class JQuickBIPlacementValidator {

    private JQuickBIPlacementValidator() {
    }

    /**
     * 按布局策略吸附坐标
     */
    public static int[] snap(int x, int y, JQuickLayoutType type) {
        JQuickLayout layout = layout(type);
        return new int[]{layout.snapToGrid(x), layout.snapToGrid(y)};
    }

    /**
     * 校验放置是否合法
     */
    public static void validate(JQuickCanvasElement element, JQuickCanvas canvas, JQuickLayoutType type) {
        if (element == null || canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素与画布均不能为 null");
        }
        if (element.isLocked()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "元素已锁定: " + element.getId());
        }
        JQuickLayout layout = layout(type);
        if (!layout.validatePlacement(element, canvas)) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_OUT_OF_BOUNDS, "元素放置越界或重叠: " + element.getId());
        }
    }

    /**
     * 校验画布版本
     */
    public static void validateVersion(JQuickCanvas canvas, long expectedVersion) {
        if (canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布不能为 null");
        }
        if (expectedVersion > 0 && canvas.getVersion() != expectedVersion) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_VERSION_CONFLICT, "画布版本冲突: " + expectedVersion + " / " + canvas.getVersion());
        }
    }

    /**
     * 校验嵌套关系，禁止拖入自身子树
     */
    public static void validateNesting(JQuickCanvas canvas, String elementId, String parentId) {
        if (canvas == null || elementId == null || elementId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布与元素标识不能为空");
        }
        if (parentId == null || parentId.trim().isEmpty()) {
            return;
        }
        if (parentId.equals(elementId)) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_CIRCULAR_NEST, "元素不能嵌套自身: " + elementId);
        }
        Set<String> visited = new HashSet<String>();
        String current = parentId;
        while (current != null) {
            if (current.equals(elementId)) {
                throw JQuickBIException.of(JQuickErrorCode.EDIT_CIRCULAR_NEST, "元素不能拖入自身子树: " + elementId);
            }
            if (!visited.add(current)) {
                throw JQuickBIException.of(JQuickErrorCode.EDIT_CIRCULAR_NEST, "画布父子关系已存在环: " + current);
            }
            JQuickCanvasElement parent = canvas.getElement(current);
            if (parent == null) {
                throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "父元素不存在: " + current);
            }
            current = parent.getParentId();
        }
    }

    private static JQuickLayout layout(JQuickLayoutType type) {
        if (type != null) {
            final JQuickLayoutType expected = type;
            List<JQuickLayout> candidates = JQuickSpiRegistry.filtered(
                    JQuickLayout.class, new java.util.function.Predicate<JQuickLayout>() {
                        @Override
                        public boolean test(JQuickLayout layout) {
                            return layout.getType() == expected;
                        }
                    });
            if (candidates != null && !candidates.isEmpty()) {
                return candidates.get(0);
            }
        }
        java.util.Optional<JQuickLayout> found = JQuickSpiRegistry.highest(JQuickLayout.class);
        if (found == null || !found.isPresent()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "未注册布局策略，无法校验放置");
        }
        return found.get();
    }
}
