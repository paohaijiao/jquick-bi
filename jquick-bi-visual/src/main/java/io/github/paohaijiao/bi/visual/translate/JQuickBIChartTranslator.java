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
package io.github.paohaijiao.bi.visual.translate;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.chart.JQuickChart;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import io.github.paohaijiao.bi.core.spi.element.JQuickComponentTranslator;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;
import io.github.paohaijiao.bi.core.spi.render.JQuickRenderResult;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.visual.binding.JQuickBIBindingMapper;
import io.github.paohaijiao.bi.visual.layout.JQuickBIChartSizer;
import io.github.paohaijiao.bi.visual.render.JQuickBIRendererRegistry;
import io.github.paohaijiao.bi.visual.theme.JQuickBITheme;
import io.github.paohaijiao.bi.visual.theme.JQuickBIThemeRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 图表元素到 HTML AST 子树的翻译器。节点构建全部交给 AST 层提供的工厂。
 */
@Priority(100)
public class JQuickBIChartTranslator implements JQuickComponentTranslator {

    @Override
    public String getId() {
        return "jquick-bi-chart";
    }

    @Override
    public boolean supports(JQuickCanvasElement element) {
        return element != null && element.getElementType() == JQuickElementType.CHART;
    }

    @Override
    public JQuickHtmlNode translate(JQuickCanvasElement element,
                                    JQuickBIDataSet dataSet,
                                    JQuickBIContext context) {
        if (element == null || context == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布元素与 BI 上下文不能为 null");
        }
        JQuickHtmlNodeFactory nodes = JQuickSpiRegistry
                .highest(JQuickHtmlNodeFactory.class).orElse(null);
        if (nodes == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "未注册 HTML 节点工厂，无法翻译图表");
        }
        Map<String, Object> options = options(element);
        JQuickChart chart = JQuickBIBindingMapper.map(element, element.getBinding(), dataSet);
        JQuickBIChartSizer.JQuickBIRenderSize size = JQuickBIChartSizer.resolve(element, options);
        chart.setWidth(size.getRenderWidth());
        chart.setHeight(size.getRenderHeight());
        JQuickBITheme theme = JQuickBIThemeRegistry.resolve(chart.getTheme(), options);
        chart.setTheme(theme.getId());

        JQuickRenderResult svg = JQuickBIRendererRegistry.render(chart, dataSet == null ? emptyDataSet() : dataSet, "SVG", options);

        JQuickHtmlNode root = nodes.createElement("div");
        nodes.setAttribute(root, "class", "jquick-bi-chart");
        nodes.setAttribute(root, "data-chart-id", element.getId());
        nodes.setAttribute(root, "data-chart-type", chart.getType().name());
        nodes.setAttribute(root, "data-theme", theme.getId());
        nodes.setAttribute(root, "data-breakpoint", size.getBreakpoint());
        nodes.setAttribute(root, "style", style(element, size));

        JQuickHtmlNode config = nodes.createElement("div");
        nodes.setAttribute(config, "class", "jquick-bi-chart-config");
        nodes.setAttribute(config, "data-config", JQuickJsonUtils.toJson(chart));
        nodes.appendChild(root, config);

        JQuickHtmlNode visual = nodes.createElement("div");
        nodes.setAttribute(visual, "class", "jquick-bi-chart-visual");
        nodes.appendChild(root, visual);
        nodes.appendChild(visual, nodes.createRaw(new String(svg.getContent(),
                java.nio.charset.StandardCharsets.UTF_8)));
        return root;
    }

    private static Map<String, Object> options(JQuickCanvasElement element) {
        Map<String, Object> options = new LinkedHashMap<String, Object>();
        if (element.getProperties() != null) {
            options.putAll(element.getProperties());
        }
        if (element.getBinding() != null && element.getBinding().getOptions() != null) {
            options.putAll(element.getBinding().getOptions());
        }
        return options;
    }

    private static String style(JQuickCanvasElement element,
                                JQuickBIChartSizer.JQuickBIRenderSize size) {
        StringBuilder out = new StringBuilder();
        out.append("position:absolute;left:").append(element.getX()).append("px;top:")
                .append(element.getY()).append("px;width:")
                .append(size.getLogicalWidth()).append("px;height:")
                .append(size.getLogicalHeight()).append("px;z-index:")
                .append(element.getzIndex()).append(';');
        JQuickStyleDeclaration declaration = element.getStyle();
        if (declaration != null && !declaration.isEmpty()) {
            out.append(declaration.toCssText());
        }
        return out.toString();
    }

    private static JQuickBIDataSet emptyDataSet() {
        JQuickBIColumn column = new JQuickBIColumn(
                "value", "value", JQuickDataType.STRING, true, 0);
        JQuickBIDataTable table = new JQuickBIDataTable(
                "empty", new ArrayList<JQuickBIColumn>(Collections.singletonList(column)),
                Collections.<io.github.paohaijiao.bi.core.model.JQuickBIRow>emptyList());
        return new JQuickBIDataSet("empty", table);
    }
}
