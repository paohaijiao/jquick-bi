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
package io.github.paohaijiao.bi.query.plan;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.regex.Pattern;
import lombok.Data;

/**
 * 连接器变量引用。生成查询时输出为 {@code {变量名}}。
 */
@Data
public final class JQuickBIVariableRef {

    private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_.]*");

    private final String name;

    public JQuickBIVariableRef(String name) {
        if (name == null || !NAME.matcher(name).matches()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "变量名不合法: " + name);
        }
        this.name = name;
    }

    @Override
    public String toString() {
        return "{" + name + "}";
    }
}
