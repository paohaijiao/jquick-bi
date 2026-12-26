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
package io.github.paohaijiao.bi.core.render;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 样式声明。以键值结构保存样式，序列化时输出 CSS 文本，不产生 HTML 片段。
 */
public class JQuickStyleDeclaration {

    private Map<String, Object> properties = new LinkedHashMap<String, Object>();

    /**
     * 构造空样式声明。
     */
    public JQuickStyleDeclaration() {
    }

    /**
     * 构造样式声明。
     */
    public JQuickStyleDeclaration(Map<String, Object> properties) {
        setProperties(properties);
    }

    private static String toCssName(String name) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isUpperCase(c)) {
                out.append('-').append(Character.toLowerCase(c));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * 返回样式属性的不可修改视图。
     */
    public Map<String, Object> getProperties() {
        return Collections.unmodifiableMap(properties);
    }

    /**
     * 设置样式属性。
     */
    public void setProperties(Map<String, Object> properties) {
        if (properties == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "样式属性不能为 null");
        }
        this.properties = new LinkedHashMap<String, Object>(properties);
    }

    /**
     * 返回单个样式值。
     */
    public Object get(String name) {
        return properties.get(name);
    }

    /**
     * 设置单个样式值。
     */
    public void set(String name, Object value) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "样式属性名不能为空");
        }
        properties.put(name, value);
    }

    /**
     * 移除单个样式属性。
     */
    public Object remove(String name) {
        return properties.remove(name);
    }

    /**
     * 判断是否包含样式属性。
     */
    public boolean contains(String name) {
        return properties.containsKey(name);
    }

    /**
     * 判断样式声明是否为空。
     */
    public boolean isEmpty() {
        return properties.isEmpty();
    }

    /**
     * 按稳定顺序输出 CSS 声明文本，键名中的驼峰写法转换为短横线写法。
     */
    public String toCssText() {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            if (out.length() > 0) {
                out.append(';');
            }
            out.append(toCssName(entry.getKey())).append(':').append(entry.getValue());
        }
        return out.toString();
    }
}
