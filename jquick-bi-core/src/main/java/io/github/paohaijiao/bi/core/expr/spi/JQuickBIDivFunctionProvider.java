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
 * {@code Builtin::DIV(dividend, divisor)}，按 8 位小数 HALF_UP 计算商。
 */
public class JQuickBIDivFunctionProvider extends JQuickBIFunctionProvider {

    public JQuickBIDivFunctionProvider() {
        super("DIV", "[BI] 按 8 位小数计算商");
    }

    @Override
    public Object invoke(List<Object> args) {
        validateArgCount(args, 2);
        return requireResult(functions.div(args.get(0), args.get(1)));
    }
}
