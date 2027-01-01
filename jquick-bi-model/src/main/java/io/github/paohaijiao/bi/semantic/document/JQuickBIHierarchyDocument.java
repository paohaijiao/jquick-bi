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
package io.github.paohaijiao.bi.semantic.document;

import io.github.paohaijiao.bi.core.semantic.JQuickHierarchy;
import io.github.paohaijiao.bi.semantic.model.JQuickBIHierarchy;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 层级下钻的持久化表示。
 */
@Data
public class JQuickBIHierarchyDocument {

    private String name;

    private List<String> dimensionNames = new ArrayList<String>();

    public static JQuickBIHierarchyDocument fromHierarchy(JQuickHierarchy hierarchy) {
        JQuickBIHierarchyDocument document = new JQuickBIHierarchyDocument();
        document.name = hierarchy.getName();
        document.dimensionNames = new ArrayList<String>(hierarchy.getDimensionNames());
        return document;
    }

    public JQuickBIHierarchy toHierarchy() {
        return new JQuickBIHierarchy(name, dimensionNames);
    }

    public void setDimensionNames(List<String> dimensionNames) {
        this.dimensionNames = dimensionNames == null ? new ArrayList<String>() : new ArrayList<String>(dimensionNames);
    }
}
