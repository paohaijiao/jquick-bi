/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.core.expr.spi;

import java.util.List;

/**
 * {@code Builtin::MIN(v1, v2, ...)}，返回参数最小值。
 */
public class JQuickBIMinFunctionProvider extends JQuickBIFunctionProvider {

    public JQuickBIMinFunctionProvider() {
        super("MIN", "[BI] 返回参数最小值");
    }

    @Override
    public Object invoke(List<Object> args) {
        return requireResult(functions.min(args.toArray()));
    }
}
