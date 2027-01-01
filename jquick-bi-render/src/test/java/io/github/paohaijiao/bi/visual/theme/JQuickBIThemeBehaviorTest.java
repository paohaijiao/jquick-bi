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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIThemeBehaviorTest {

    @Test
    void paletteCyclesAndIsolationIsPreserved() {
        JQuickBITheme theme = new JQuickBITheme("theme-1", "销售主题");
        List<String> palette = new ArrayList<String>(Arrays.asList("#ff0000", "#00ff00"));
        theme.setPalette(palette);
        palette.add("#0000ff");

        assertEquals("#ff0000", theme.color(0));
        assertEquals("#00ff00", theme.color(1));
        assertEquals("#ff0000", theme.color(2));
        assertEquals("#ff0000", theme.color(-4));
        assertEquals(2, theme.getPalette().size());
        assertThrows(UnsupportedOperationException.class, () -> theme.getPalette().add("#111111"));
    }

    @Test
    void themePropertiesAreExposedAsReadOnlyMap() {
        JQuickBITheme theme = new JQuickBITheme("theme-2", "运营主题");
        theme.setFontSize(16);
        theme.setFontFamily("serif");
        theme.setRiseRedFallGreen(true);

        Map<String, Object> properties = theme.toMap();
        assertEquals("theme-2", properties.get("id"));
        assertEquals(16, properties.get("fontSize"));
        assertEquals("serif", properties.get("fontFamily"));
        assertEquals(Boolean.TRUE, properties.get("riseRedFallGreen"));
        assertTrue(properties.containsKey("palette"));
    }

    @Test
    void invalidThemeValuesAreRejected() {
        JQuickBITheme theme = new JQuickBITheme("theme-3", "仓储主题");
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> theme.setId(" ")).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> theme.setPalette(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> theme.setFontSize(0)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> theme.setFontFamily("")).getErrorCode());
    }
}
