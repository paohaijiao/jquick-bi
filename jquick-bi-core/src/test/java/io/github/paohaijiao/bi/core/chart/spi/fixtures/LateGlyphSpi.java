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
package io.github.paohaijiao.bi.core.chart.spi.fixtures;

import io.github.paohaijiao.bi.core.chart.spi.JQuickSpi;

/**
 * 低优先级扩展：与 {@link EarlyGlyphSpi} 声明同一个 type，按 order 规则不应覆盖前者。
 */
@JQuickSpi(name = "LateGlyph", order = 20, type = "priority-glyph", description = "order=20 的同键扩展图表")
public class LateGlyphSpi {
}
