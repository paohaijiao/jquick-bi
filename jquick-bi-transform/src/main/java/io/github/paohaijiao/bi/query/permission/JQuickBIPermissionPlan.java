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
package io.github.paohaijiao.bi.query.permission;

import io.github.paohaijiao.bi.core.query.JQuickQueryFilter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.Data;

/**
 * 合并后的行级过滤与列级脱敏规则。
 */
@Data
public class JQuickBIPermissionPlan {

    private final List<JQuickQueryFilter> rowFilters = new ArrayList<JQuickQueryFilter>();

    private final Set<String> maskedColumns = new LinkedHashSet<String>();

    private final Set<String> referencedVariables = new LinkedHashSet<String>();

    private final String canonical;

    public JQuickBIPermissionPlan(List<JQuickQueryFilter> rowFilters, Set<String> maskedColumns, Set<String> referencedVariables, String canonical) {
        this.rowFilters.addAll(rowFilters);
        this.maskedColumns.addAll(maskedColumns);
        this.referencedVariables.addAll(referencedVariables);
        this.canonical = canonical;
    }

    public List<JQuickQueryFilter> getRowFilters() {
        return Collections.unmodifiableList(rowFilters);
    }

    public Set<String> getMaskedColumns() {
        return Collections.unmodifiableSet(maskedColumns);
    }

    public Set<String> getReferencedVariables() {
        return Collections.unmodifiableSet(referencedVariables);
    }

}
