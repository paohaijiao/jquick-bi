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
package io.github.paohaijiao.bi.integration;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.integration.app.JQuickBIIntegrationFixtures;
import io.github.paohaijiao.bi.query.adapter.JQuickBIConnectorRequest;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDataSourceMetadata;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;

import java.util.Map;

/**
 * 测试用高优先级连接器适配器。只支持专用数据源，不影响 H2 示例。
 */
@Priority(1)
public final class JQuickIntegrationTestConnectorAdapter implements JQuickBIConnectorAdapter {

    @Override
    public String getId() {
        return "integration.test.connector";
    }

    @Override
    public boolean supports(JQuickDataSourceConfig config) {
        return config != null && "custom-source".equals(config.getId());
    }

    @Override
    public JQuickBIDataSet execute(JQuickBIConnectorRequest request,
                                   JQuickBIContext context,
                                   Map<String, Object> variables) {
        return JQuickBIIntegrationFixtures.dataSet();
    }

    @Override
    public JQuickBIDataSourceMetadata probe(JQuickDataSourceConfig config,
                                            JQuickBIContext context) {
        return new JQuickBIDataSourceMetadata(config.getId(), "CUSTOM", true, "test adapter");
    }
}
