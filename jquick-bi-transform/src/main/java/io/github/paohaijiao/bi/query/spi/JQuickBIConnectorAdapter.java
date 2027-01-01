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
package io.github.paohaijiao.bi.query.spi;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.query.adapter.JQuickBIConnectorRequest;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDataSourceMetadata;

import java.util.Map;

/**
 * 数据源适配器。实现通过优先级仲裁，新增连接器无需改动调用方。
 */
public interface JQuickBIConnectorAdapter {

    String getId();

    boolean supports(JQuickDataSourceConfig config);

    JQuickBIDataSet execute(JQuickBIConnectorRequest request, JQuickBIContext context, Map<String, Object> variables);

    JQuickBIDataSourceMetadata probe(JQuickDataSourceConfig config, JQuickBIContext context);
}
