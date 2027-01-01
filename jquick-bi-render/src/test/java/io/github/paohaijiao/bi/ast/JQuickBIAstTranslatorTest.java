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
package io.github.paohaijiao.bi.ast;

import io.github.paohaijiao.bi.ast.support.JQuickBIAstTestCanvasElement;
import io.github.paohaijiao.bi.ast.translate.*;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.*;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickComponentTranslator;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通用组件翻译器测试。
 */
public class JQuickBIAstTranslatorTest {

    private final JQuickBIContext context = JQuickBIContext.builder()
            .variables(Collections.singletonMap("license.allowed", Boolean.TRUE)).build();

    @Test
    public void translatorsAreRegistered() {
        long astTranslators = JQuickSpiRegistry.all(JQuickComponentTranslator.class).stream()
                .filter(translator -> translator.getId().startsWith("jquick-bi-ast"))
                .count();
        assertEquals(6L, astTranslators);
    }

    @Test
    public void textTranslatorEscapesContent() {
        JQuickBIAstTestCanvasElement element =
                new JQuickBIAstTestCanvasElement("t1", JQuickElementType.TEXT);
        element.getProperties().put("text", "<b>x</b>");
        JQuickHtmlNode node = new JQuickBIAstTextTranslator().translate(element, null, context);
        assertTrue(node.toString().contains("&lt;b&gt;x&lt;/b&gt;"));
    }

    @Test
    public void imageTranslatorUsesWorkbookTagName() {
        JQuickBIAstTestCanvasElement element =
                new JQuickBIAstTestCanvasElement("i1", JQuickElementType.IMAGE);
        element.getProperties().put("src", "a.png");
        element.getProperties().put("alt", "logo");
        String html = new JQuickBIAstImageTranslator().translate(element, null, context).toString();
        assertTrue(html.startsWith("<image"));
        assertTrue(html.contains("src=\"a.png\""));
        assertTrue(html.contains("alt=\"logo\""));
    }

    @Test
    public void containerAndButtonTranslatorsRenderText() {
        JQuickBIAstTestCanvasElement container =
                new JQuickBIAstTestCanvasElement("c1", JQuickElementType.CONTAINER);
        container.getProperties().put("text", "panel");
        assertTrue(new JQuickBIAstContainerTranslator()
                .translate(container, null, context).toString().contains("panel"));

        JQuickBIAstTestCanvasElement button =
                new JQuickBIAstTestCanvasElement("b1", JQuickElementType.BUTTON);
        button.getProperties().put("label", "OK");
        assertTrue(new JQuickBIAstButtonTranslator()
                .translate(button, null, context).toString().contains("<button"));
    }

    @Test
    public void filterTranslatorChoosesWorkbookControl() {
        JQuickBIAstTestCanvasElement filter =
                new JQuickBIAstTestCanvasElement("f1", JQuickElementType.FILTER);
        filter.getProperties().put("control", "checkbox");
        filter.getProperties().put("checked", "true");
        String html = new JQuickBIAstFilterTranslator().translate(filter, null, context).toString();
        assertTrue(html.startsWith("<checkbox"));
        assertTrue(html.contains("checked"));

        filter.getProperties().put("control", "select");
        assertTrue(new JQuickBIAstFilterTranslator()
                .translate(filter, null, context).toString().contains("comboBoxField"));
    }

    @Test
    public void tableTranslatorBuildsRowsFromDataSet() {
        JQuickBIAstTestCanvasElement element =
                new JQuickBIAstTestCanvasElement("d1", JQuickElementType.TABLE);
        JQuickBIColumn name = new JQuickBIColumn("name", "Name", JQuickDataType.STRING, true, 0);
        JQuickBIColumn amount = new JQuickBIColumn("amount", "Amount", JQuickDataType.INTEGER, true, 1);
        JQuickBIRow row = new JQuickBIRow(Arrays.asList("name", "amount"),
                Arrays.<Object>asList("A", Integer.valueOf(3)));
        JQuickBIDataTable table = new JQuickBIDataTable("t",
                Arrays.asList(name, amount), Collections.singletonList(row));
        JQuickBIDataSet dataSet = new JQuickBIDataSet("ds", table);

        String html = new JQuickBIAstTableTranslator()
                .translate(element, dataSet, context).toString();
        assertTrue(html.startsWith("<table"));
        assertTrue(html.contains("<th>Name</th>"));
        assertTrue(html.contains("<td>A</td>"));
        assertTrue(html.contains("<td>3</td>"));
    }
}
