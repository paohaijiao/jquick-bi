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
package io.github.paohaijiao.bi.core.expr;

import java.util.List;
import java.util.Map;

/**
 * 表达式语法树节点。
 *
 * <p>线程安全：实现需保证树结构构建完成后只读。</p>
 */
public interface JQuickExpressionNode {

    /**
     * 返回节点类型。
     *
     * @return 节点类型
     */
    JQuickExpressionNodeType getNodeType();

    /**
     * 返回节点携带的词法值。
     *
     * @return 词法值
     */
    String getValue();

    /**
     * 返回子节点清单的不可变视图。
     *
     * @return 子节点清单
     */
    List<JQuickExpressionNode> getChildren();

    /**
     * 返回节点附加属性。
     *
     * @return 只读属性映射
     */
    Map<String, Object> getAttributes();
}
