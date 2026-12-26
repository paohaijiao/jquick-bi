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
package io.github.paohaijiao.bi.data;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;

/**
 * 测试构造工具。
 */
public final class JQuickBITestSupport {

    private JQuickBITestSupport() {
    }

    public static JQuickBICanvas canvas() {
        return new JQuickBICanvas("canvas-1", "销售看板", 800, 600, "#ffffff", "theme-a", JQuickLayoutType.ABSOLUTE);
    }

    public static JQuickBICanvas canvas(int width, int height) {
        return new JQuickBICanvas("canvas-1", "测试画布", width, height);
    }

    public static JQuickBICanvasElement element(String id, int x, int y, int width, int height) {
        return new JQuickBICanvasElement(id, JQuickElementType.TEXT, x, y, width, height, 0);
    }
}
