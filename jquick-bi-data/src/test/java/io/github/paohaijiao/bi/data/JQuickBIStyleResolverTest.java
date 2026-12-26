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

import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.data.style.JQuickBIStyleResolver;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 主题继承与元素样式覆盖测试。
 */
class JQuickBIStyleResolverTest {

    @Test
    void elementOverridesThemeAndKeepsFallbackProperties() {
        JQuickBIStyleResolver resolver = new JQuickBIStyleResolver();
        Map<String, Object> theme = new LinkedHashMap<String, Object>();
        theme.put("color", "red");
        theme.put("fontSize", 12);
        resolver.registerTheme("theme-a", theme);

        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBICanvasElement element = JQuickBITestSupport.element("a", 0, 0, 10, 10);
        element.getStyle().set("color", "blue");

        JQuickStyleDeclaration resolved = resolver.resolve(canvas, element);
        assertEquals("blue", resolved.get("color"));
        assertEquals(12, resolved.get("fontSize"));
    }
}
