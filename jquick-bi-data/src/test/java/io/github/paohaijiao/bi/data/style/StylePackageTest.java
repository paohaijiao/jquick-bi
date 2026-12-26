/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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

package io.github.paohaijiao.bi.data.style;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class StylePackageTest {

    /**
     * 校验元素样式覆盖主题样式。
     */
    @Test
    void elementStyleOverridesThemeStyle() {
        JQuickBIStyleResolver resolver = new JQuickBIStyleResolver();
        Map<String, Object> theme = new LinkedHashMap<String, Object>();
        theme.put("color", "#333333");
        theme.put("fontSize", 12);
        resolver.registerTheme("theme-a", theme);
        JQuickBICanvasElement element = JQuickBITestSupport.element("text-1", 0, 0, 100, 40);
        Map<String, Object> override = new LinkedHashMap<String, Object>();
        override.put("color", "#ff0000");
        element.setStyle(new JQuickStyleDeclaration(override));
        JQuickStyleDeclaration resolved = resolver.resolve(JQuickBITestSupport.canvas(), element);
        assertEquals("#ff0000", resolved.getProperties().get("color"));
        assertEquals(12, resolved.getProperties().get("fontSize"));
    }

    /**
     * 校验非法参数被拒绝。
     */
    @Test
    void invalidArgumentsAreRejected() {
        JQuickBIStyleResolver resolver = new JQuickBIStyleResolver();
        JQuickBICanvasElement element = JQuickBITestSupport.element("text-1", 0, 0, 100, 40);
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> resolver.registerTheme(" ", new LinkedHashMap<String, Object>())).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> resolver.resolve(null, element)).getErrorCode());
    }
}
