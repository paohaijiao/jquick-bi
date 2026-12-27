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
package io.github.paohaijiao.bi.query.adapter;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorTypeRule;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 数据库数据源的默认类型规则：连接器代码取子类型大写形式。
 */
@Priority(100)
public class JQuickBIDatabaseConnectorTypeRule implements JQuickBIConnectorTypeRule {

    private static final Set<String> SUB_TYPES = Collections.unmodifiableSet(
            new LinkedHashSet<String>(Arrays.asList(
                    "MYSQL", "H2", "POSTGRESQL", "ORACLE", "CLICKHOUSE", "SQLITE",
                    "DB2", "DERBY", "HIVE", "IMPALA", "KINGBASE", "SYBASE",
                    "DAMENG", "INFORMIX")));

    @Override
    public JQuickDataSourceType getType() {
        return JQuickDataSourceType.DATABASE;
    }

    @Override
    public Set<String> supportedSubTypes() {
        return SUB_TYPES;
    }
}
