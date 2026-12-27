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
package io.github.paohaijiao.bi.query.exec;

import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickQueryResultMeta;
import lombok.Data;

/**
 * 查询结果与执行元信息。
 */
@Data
public class JQuickBIQueryOutcome {

    private final JQuickBIDataSet dataSet;

    private final JQuickQueryResultMeta meta;

    public JQuickBIQueryOutcome(JQuickBIDataSet dataSet, JQuickQueryResultMeta meta) {
        this.dataSet = dataSet;
        this.meta = meta;
    }

}
