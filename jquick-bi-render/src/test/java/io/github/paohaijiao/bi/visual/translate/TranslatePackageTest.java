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

package io.github.paohaijiao.bi.visual.translate;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** io/github/paohaijiao/bi/visual/translate 包级业务测试。 */
class TranslatePackageTest {

    /**
     * 校验转换器支持图表元素并拒绝缺失上下文。
     */
    @Test
    void translatorSupportsChartElementsAndRejectsMissingContext() {
        JQuickBIChartTranslator translator = new JQuickBIChartTranslator();
        assertTrue(translator.supports(JQuickBITestSupport.element(
                "chart-1", 400, 300, null)));
        assertFalse(translator.supports(null));
        assertThrows(JQuickBIException.class,
                () -> translator.translate(null, null, JQuickBIContext.builder().build()));
    }
}
