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

package io.github.paohaijiao.bi.query.registry;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** io/github/paohaijiao/bi/query/registry 包级业务测试：数据源注册与明文凭据拦截。 */
class RegistryPackageTest {

    /**
     * 校验数据源注册中心登记与查找配置。
     */
    @Test
    void registryStoresAndLooksUpConfig() {
        JQuickBIDataSourceRegistry registry = new JQuickBIDataSourceRegistry();
        JQuickDataSourceConfig config = new JQuickDataSourceConfig();
        config.setId("ds-1");
        config.setType(JQuickDataSourceType.REST);
        registry.register(config);

        assertNotNull(registry.get("ds-1"));
        assertNotNull(registry.find("ds-1"));
        assertEquals(1, registry.all().size());
        registry.remove("ds-1");
        assertEquals(JQuickErrorCode.CONFIG_INVALID,
                assertThrows(JQuickBIException.class, () -> registry.get("ds-1")).getErrorCode());
    }

    /**
     * 校验数据源注册中心拒绝明文凭据但允许凭据引用。
     */
    @Test
    void registryRejectsPlaintextCredentialsButAllowsReferences() {
        JQuickBIDataSourceRegistry registry = new JQuickBIDataSourceRegistry();
        JQuickDataSourceConfig bad = new JQuickDataSourceConfig();
        bad.setId("ds-sec");
        bad.setType(JQuickDataSourceType.REST);
        bad.setConnectionParams(Collections.<String, Object>singletonMap("password", "plain-text"));
        assertEquals(JQuickErrorCode.CONFIG_INVALID,
                assertThrows(JQuickBIException.class, () -> registry.register(bad)).getErrorCode());

        JQuickDataSourceConfig good = new JQuickDataSourceConfig();
        good.setId("ds-ref");
        good.setType(JQuickDataSourceType.REST);
        good.setConnectionParams(Collections.<String, Object>singletonMap("password", "{vault.pwd}"));
        registry.register(good);
        assertNotNull(registry.get("ds-ref"));
    }
}
