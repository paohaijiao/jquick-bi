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

package io.github.paohaijiao.bi.visual.theme;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/visual/theme 包级业务测试：主题配色循环与默认属性。 */
class ThemePackageTest {

    /**
     * 校验主题配色按序号循环取色并导出只读属性映射。
     */
    @Test
    void themeColorCyclesAndExportsReadOnlyProperties() {
        JQuickBITheme theme = new JQuickBITheme("t1", "默认主题");
        theme.setPalette(Arrays.asList("#f00", "#0f0"));
        assertEquals("#f00", theme.color(0));
        assertEquals("#0f0", theme.color(1));
        assertEquals("#f00", theme.color(2));
        assertEquals("#f00", theme.color(-1));

        Map<String, Object> map = theme.toMap();
        assertEquals("t1", map.get("id"));
        assertEquals("sans-serif", map.get("fontFamily"));
        assertEquals(12, map.get("fontSize"));
        assertEquals(Boolean.FALSE, map.get("riseRedFallGreen"));
    }

    /**
     * 校验主题标识、配色与字号合法性。
     */
    @Test
    void themeValidatesIdPaletteAndFontSize() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> new JQuickBITheme(" ", "x")).getErrorCode());
        JQuickBITheme theme = new JQuickBITheme("t2", "主题");
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> theme.setPalette(java.util.Collections.<String>emptyList())).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> theme.setFontSize(0)).getErrorCode());
    }
}
