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

package io.github.paohaijiao.bi.server.config;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * io/github/paohaijiao/bi/server/config 包级业务测试：服务配置映射与校验。
 */
class ConfigPackageTest {

    /**
     * 校验 fromMap 应用配置值并校验默认配置。
     */
    @Test
    void fromMapAppliesValuesAndValidatesDefaults() {
        JQuickServerConfig defaults = new JQuickServerConfig();
        defaults.validate();
        assertEquals(8080, defaults.getPort());
        assertEquals("/bi", defaults.getContextPath());

        Map<String, Object> values = new LinkedHashMap<String, Object>();
        values.put("port", 9090);
        values.put("contextPath", "analytics");
        values.put("gzipEnabled", true);
        JQuickServerConfig config = JQuickServerConfig.fromMap(values);
        assertEquals(9090, config.getPort());
        assertEquals("/analytics", config.getContextPath());
        assertEquals(true, config.isGzipEnabled());
    }

    /**
     * 校验 fromMap 拒绝非法端口与线程池配置。
     */
    @Test
    void fromMapRejectsInvalidPortAndPool() {
        assertEquals(JQuickErrorCode.CONFIG_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickServerConfig.fromMap(
                                java.util.Collections.<String, Object>singletonMap("port", 70000)))
                        .getErrorCode());
        Map<String, Object> badPool = new LinkedHashMap<String, Object>();
        badPool.put("corePoolSize", 8);
        badPool.put("maxPoolSize", 4);
        assertEquals(JQuickErrorCode.CONFIG_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickServerConfig.fromMap(badPool)).getErrorCode());
    }
}
