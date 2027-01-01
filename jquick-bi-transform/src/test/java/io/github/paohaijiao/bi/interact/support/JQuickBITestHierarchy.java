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
package io.github.paohaijiao.bi.interact.support;

import io.github.paohaijiao.bi.core.semantic.JQuickHierarchy;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 测试用层级定义。
 */
public final class JQuickBITestHierarchy implements JQuickHierarchy {

    private final List<String> dimensions;

    /**
     * 创建层级定义。
     *
     * @param dimensions 维度名称
     */
    public JQuickBITestHierarchy(String... dimensions) {
        this.dimensions = Collections.unmodifiableList(Arrays.asList(dimensions));
    }

    @Override
    public String getName() {
        return "region";
    }

    @Override
    public List<String> getDimensionNames() {
        return dimensions;
    }
}
