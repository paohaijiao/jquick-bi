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
 * {@code Builtin::CHOOSE(condition, whenTrue, whenFalse)}，按条件选择分支。
 *
 * <p>使用 CHOOSE 而非 IF，是因为 IF 与 jquick-java 语法关键字冲突，无法经 Builtin 分派。</p>
 */
public class JQuickBIChooseFunctionProvider extends JQuickBIFunctionProvider {

    public JQuickBIChooseFunctionProvider() {
        super("CHOOSE", "[BI] 按条件选择分支");
    }

    @Override
    public Object invoke(List<Object> args) {
        validateArgCount(args, 3);
        return requireResult(functions.choose(args.get(0), args.get(1), args.get(2)));
    }
}
