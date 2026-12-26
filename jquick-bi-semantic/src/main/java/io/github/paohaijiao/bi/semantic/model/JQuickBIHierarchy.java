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
package io.github.paohaijiao.bi.semantic.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.semantic.JQuickHierarchy;
import io.github.paohaijiao.bi.core.semantic.JQuickTimeGranularity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 层级下钻实现。
 */
public class JQuickBIHierarchy implements JQuickHierarchy {

    private String name;

    private List<String> dimensionNames = new ArrayList<String>();

    public JQuickBIHierarchy() {
    }

    public JQuickBIHierarchy(String name, List<String> dimensionNames) {
        setName(name);
        setDimensionNames(dimensionNames);
    }

    /**
     * 按时间粒度生成下钻维度路径，自动补齐中间粒度。
     */
    public static List<String> timePath(String prefix, JQuickTimeGranularity from, JQuickTimeGranularity to) {
        if (prefix == null || prefix.trim().isEmpty() || from == null || to == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "前缀与时间粒度均不能为空");
        }
        if (from.ordinal() > to.ordinal()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "起始粒度不能细于结束粒度");
        }
        List<String> path = new ArrayList<String>();
        JQuickTimeGranularity[] values = JQuickTimeGranularity.values();
        for (int i = from.ordinal(); i <= to.ordinal(); i++) {
            path.add(prefix + "." + values[i].name().toLowerCase(Locale.ROOT));
        }
        return Collections.unmodifiableList(path);
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "层级名称不能为空");
        }
        this.name = name;
    }

    @Override
    public List<String> getDimensionNames() {
        return Collections.unmodifiableList(dimensionNames);
    }

    public void setDimensionNames(List<String> dimensionNames) {
        if (dimensionNames == null || dimensionNames.size() < 2) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "层级至少包含两个维度");
        }
        this.dimensionNames = new ArrayList<String>(dimensionNames);
    }
}
