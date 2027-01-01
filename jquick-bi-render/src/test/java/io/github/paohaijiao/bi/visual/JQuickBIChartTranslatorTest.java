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
package io.github.paohaijiao.bi.visual;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.chart.JQuickChartType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.visual.support.JQuickBITestSupport;
import io.github.paohaijiao.bi.visual.translate.JQuickBIChartTranslator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIChartTranslatorTest {

    private final JQuickBIChartTranslator translator = new JQuickBIChartTranslator();
    private final JQuickBIContext context = JQuickBIContext.builder()
            .tenantId("tenant-1").userId("user-1").build();

    @Test
    void translatesEveryChartTypeIntoAstSubtree() {
        for (JQuickChartType type : JQuickChartType.values()) {
            JQuickCanvasElement element = JQuickBITestSupport.element(
                    "chart-" + type.name(), 400, 300,
                    JQuickBITestSupport.map(
                            "chartType", type.name(),
                            "title", type.name(),
                            "theme", "dark",
                            "dimensionFields", "region",
                            "measureFields", "amount"));
            assertTrue(translator.supports(element));
            JQuickHtmlNode node = translator.translate(
                    element, JQuickBITestSupport.dataSet(), context);
            String html = node.toString();
            assertTrue(html.contains("class=\"jquick-bi-chart\""), html);
            assertTrue(html.contains("data-chart-type=\"" + type.name() + "\""), html);
            assertTrue(html.contains("data-theme=\"dark\""), html);
            assertTrue(html.contains("data-breakpoint=\"small\""), html);
            assertTrue(html.contains("jquick-bi-chart-config"), html);
            assertTrue(html.contains("<svg"), html);
        }
    }

    @Test
    void rejectsNonChartElements() {
        JQuickBITestSupport.JQuickBITestElement element = JQuickBITestSupport.JQuickBITestElement.class.cast(
                JQuickBITestSupport.element("text-1", 100, 20, null));
        element.setElementType(JQuickElementType.TEXT);
        assertFalse(translator.supports(element));
    }
}
