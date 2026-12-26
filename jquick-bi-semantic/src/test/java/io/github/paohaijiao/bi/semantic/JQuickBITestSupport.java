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
package io.github.paohaijiao.bi.semantic;

import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.model.JQuickFieldMeta;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;

/**
 * 测试构造工具。
 */
final class JQuickBITestSupport {

    private JQuickBITestSupport() {
    }

    static JQuickFieldMeta field(String name, JQuickDataType dataType) {
        return new JQuickFieldMeta(name, name, dataType, true);
    }

    static JQuickBIDataSetDefinition definition() {
        return new JQuickBIDataSetDefinition("ds-def-1", "销售数据集", "ds-1", "table")
                .addField(field("region", JQuickDataType.STRING))
                .addField(field("amount", JQuickDataType.DOUBLE))
                .addField(field("status", JQuickDataType.STRING))
                .addField(field("province", JQuickDataType.STRING))
                .addField(field("city", JQuickDataType.STRING));
    }
}
