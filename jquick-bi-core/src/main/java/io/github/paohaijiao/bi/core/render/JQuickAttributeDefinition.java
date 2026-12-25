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
import io.github.paohaijiao.bi.core.license.JQuickFeatureKey;
import lombok.Data;

/**
 * HTML 属性定义。名称、转义策略与授权标识由元素定义方声明。
 *
 * <p>线程安全：实例构造完成后只读。</p>
 */
@Data
public class JQuickAttributeDefinition {

    private String name;

    private String type;

    private boolean booleanAttribute;

    private JQuickEscapeStrategy escapeStrategy = JQuickEscapeStrategy.HTML_ATTRIBUTE;

    private Object defaultValue;

    private JQuickFeatureKey featureKey;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickAttributeDefinition() {
    }

    /**
     * 构造属性定义。
     *
     * @param name 属性名称，不可为空
     * @param type 属性类型描述
     * @throws JQuickBIException name 为空
     */
    public JQuickAttributeDefinition(String name, String type) {
        setName(name);
        this.type = type;
    }

    /**
     * 设置属性名称。
     *
     * @param name 属性名称，不可为空
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "属性名称不能为空");
        }
        this.name = name;
    }

    /**
     * 设置转义策略。
     *
     * @param escapeStrategy 转义策略，不可为 null
     */
    public void setEscapeStrategy(JQuickEscapeStrategy escapeStrategy) {
        if (escapeStrategy == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "转义策略不能为 null");
        }
        this.escapeStrategy = escapeStrategy;
    }

}
