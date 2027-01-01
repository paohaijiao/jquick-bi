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
package io.github.paohaijiao.bi.visual.support;

import io.github.paohaijiao.bi.core.canvas.JQuickBinding;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.model.JQuickBIColumn;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickBIDataTable;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickBIRow;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 可视化测试构造工具。
 */
public final class JQuickBITestSupport {

    private JQuickBITestSupport() {
    }

    public static Map<String, Object> map(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }

    public static JQuickBIDataSet dataSet() {
        List<JQuickBIColumn> columns = Arrays.asList(
                new JQuickBIColumn("region", "地区", JQuickDataType.STRING, true, 0),
                new JQuickBIColumn("amount", "金额", JQuickDataType.DECIMAL, true, 1),
                new JQuickBIColumn("profit", "利润", JQuickDataType.DECIMAL, true, 2),
                new JQuickBIColumn("channel", "渠道", JQuickDataType.STRING, true, 3));
        List<String> names = Arrays.asList("region", "amount", "profit", "channel");
        List<JQuickBIRow> rows = Arrays.asList(
                new JQuickBIRow(names, Arrays.<Object>asList("华东", 120, 30, "online")),
                new JQuickBIRow(names, Arrays.<Object>asList("华南", null, 45, "offline")),
                new JQuickBIRow(names, Arrays.<Object>asList(null, 80, 20, "online")));
        return new JQuickBIDataSet("sales", new JQuickBIDataTable("sales", columns, rows));
    }

    public static JQuickBinding binding(Map<String, Object> options) {
        return new JQuickBITestBinding(options);
    }

    public static JQuickCanvasElement element(String id, int width, int height,
                                              Map<String, Object> options) {
        return new JQuickBITestElement(id, width, height, options);
    }

    /**
     * 测试绑定实现。
     */
    public static final class JQuickBITestBinding implements JQuickBinding {

        private final Map<String, Object> options;

        private JQuickBITestBinding(Map<String, Object> options) {
            this.options = options == null
                    ? Collections.<String, Object>emptyMap()
                    : new LinkedHashMap<String, Object>(options);
        }

        @Override
        public String getDataSetDefinitionId() {
            return "sales-definition";
        }

        @Override
        public String getField() {
            return "amount";
        }

        @Override
        public String getParameterName() {
            return null;
        }

        @Override
        public JQuickExpression getExpression() {
            return null;
        }

        @Override
        public Map<String, Object> getOptions() {
            return Collections.unmodifiableMap(options);
        }
    }

    /**
     * 测试画布元素实现。
     */
    @Data
    public static final class JQuickBITestElement implements JQuickCanvasElement {

        private final String id;
        private final Map<String, Object> properties;
        private final JQuickBinding binding;
        private JQuickElementType type = JQuickElementType.CHART;
        private int x;
        private int y;
        private int width;
        private int height;
        private int zIndex;
        private boolean visible = true;
        private boolean locked;
        private String parentId;
        private JQuickStyleDeclaration style = new JQuickStyleDeclaration();

        private JQuickBITestElement(String id, int width, int height, Map<String, Object> options) {
            this.id = id;
            this.width = width;
            this.height = height;
            this.properties = options == null
                    ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(options);
            this.binding = new JQuickBITestBinding(properties);
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public JQuickElementType getElementType() {
            return type;
        }

        public void setElementType(JQuickElementType type) {
            this.type = type;
        }

        @Override
        public int getX() {
            return x;
        }

        @Override
        public void setX(int x) {
            this.x = x;
        }

        @Override
        public int getY() {
            return y;
        }

        @Override
        public void setY(int y) {
            this.y = y;
        }

        @Override
        public int getWidth() {
            return width;
        }

        @Override
        public void setWidth(int width) {
            this.width = width;
        }

        @Override
        public int getHeight() {
            return height;
        }

        @Override
        public void setHeight(int height) {
            this.height = height;
        }

        @Override
        public int getzIndex() {
            return zIndex;
        }

        @Override
        public void setzIndex(int zIndex) {
            this.zIndex = zIndex;
        }

        @Override
        public boolean isVisible() {
            return visible;
        }

        @Override
        public boolean isLocked() {
            return locked;
        }

        @Override
        public String getParentId() {
            return parentId;
        }

        @Override
        public JQuickBinding getBinding() {
            return binding;
        }

        @Override
        public JQuickStyleDeclaration getStyle() {
            return style;
        }

        public void setStyle(JQuickStyleDeclaration style) {
            this.style = style == null ? new JQuickStyleDeclaration() : style;
        }

        @Override
        public Map<String, Object> getProperties() {
            return Collections.unmodifiableMap(properties);
        }
    }
}
