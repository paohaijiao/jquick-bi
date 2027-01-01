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
package io.github.paohaijiao.bi.ast.translate;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstText;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

/**
 * 数据集到表格 AST 的翻译器。清单未包含 thead / tbody，因此使用 tr / th / td。
 */
@Priority(200)
public class JQuickBIAstTableTranslator extends JQuickBIAstAbstractTranslator {

    private static String label(JQuickBIColumn column) {
        if (column.getLabel() != null && !column.getLabel().trim().isEmpty()) {
            return column.getLabel();
        }
        return column.getName();
    }

    @Override
    public String getId() {
        return "jquick-bi-ast-table";
    }

    @Override
    public boolean supports(JQuickCanvasElement element) {
        return element != null && element.getElementType() == JQuickElementType.TABLE;
    }

    @Override
    public JQuickHtmlNode translate(JQuickCanvasElement element, JQuickBIDataSet dataSet, JQuickBIContext context) {
        require(element, context);
        JQuickBIAstElement root = root("table", element, context);
        if (root.isCreationBlocked() || dataSet == null) {
            return root;
        }
        JQuickBIDataTable table = dataSet.firstTable();
        JQuickBIAstElement header = JQuickBIAstElement.create("tr", context, null, false);
        for (JQuickBIColumn column : table.getColumns()) {
            JQuickBIAstElement cell = JQuickBIAstElement.create("th", context, null, false);
            cell.appendChild(new JQuickBIAstText(label(column)));
            header.appendChild(cell);
        }
        root.appendChild(header);
        for (JQuickBIRow row : table.getRows()) {
            JQuickBIAstElement line = JQuickBIAstElement.create("tr", context, null, false);
            for (JQuickBIColumn column : table.getColumns()) {
                JQuickBIAstElement cell = JQuickBIAstElement.create("td", context, null, false);
                Object value = row.get(column.getName());
                cell.appendChild(new JQuickBIAstText(value == null ? "" : String.valueOf(value)));
                line.appendChild(cell);
            }
            root.appendChild(line);
        }
        return root;
    }
}
