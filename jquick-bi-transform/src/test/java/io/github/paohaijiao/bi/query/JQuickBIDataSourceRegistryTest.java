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
package io.github.paohaijiao.bi.query;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.query.adapter.JQuickBIConnectorTypeResolver;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDataSourceMetadata;
import io.github.paohaijiao.bi.query.adapter.JQuickBIDefaultConnectorAdapter;
import io.github.paohaijiao.bi.query.registry.JQuickBIDataSourceRegistry;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JQuickBIDataSourceRegistryTest {

    @Test
    void rejectsPlaintextCredentialsButAcceptsReferences() {
        JQuickBIDataSourceRegistry registry = new JQuickBIDataSourceRegistry(
                Collections.singletonList(new JQuickBIDefaultConnectorAdapter()));
        JQuickDataSourceConfig invalid = JQuickBITestSupport.config(
                "ds-bad", JQuickDataSourceType.DATABASE, "MYSQL", false);
        Map<String, Object> params = new LinkedHashMap<String, Object>(invalid.getConnectionParams());
        params.put("password", "secret");
        invalid.setConnectionParams(params);

        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> registry.register(invalid));
        assertEquals(JQuickErrorCode.CONFIG_INVALID, error.getErrorCode());

        JQuickDataSourceConfig valid = JQuickBITestSupport.config(
                "ds-1", JQuickDataSourceType.DATABASE, "MYSQL", true);
        registry.register(valid);
        assertEquals("ds-1", registry.get("ds-1").getId());
    }

    @Test
    void resolvesAllRequiredConnectorTypes() {
        assertEquals("MYSQL", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("mysql", JQuickDataSourceType.DATABASE, "MYSQL", false)));
        assertEquals("H2", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("h2", JQuickDataSourceType.DATABASE, "H2", false)));
        assertEquals("CSV", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("csv", JQuickDataSourceType.FILE, "CSV", false)));
        assertEquals("JSON", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("json", JQuickDataSourceType.FILE, "JSON", false)));
        assertEquals("CURL", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("rest", JQuickDataSourceType.REST, "REST", false)));
    }

    @Test
    void probeReturnsMetadataWithoutOpeningNetworkWhenNoProbeQuery() {
        JQuickBIDataSourceRegistry registry = new JQuickBIDataSourceRegistry(
                Collections.singletonList(new JQuickBIDefaultConnectorAdapter()));
        registry.register(JQuickBITestSupport.config(
                "ds-1", JQuickDataSourceType.DATABASE, "MYSQL", false));

        JQuickBIDataSourceMetadata metadata = registry.probe(
                "ds-1", JQuickBITestSupport.context("tenant-a"));

        assertEquals("MYSQL", metadata.getConnectorType());
        assertFalse(metadata.isReachable());
        assertFalse(registry.all().isEmpty());
    }

    @Test
    void removesDisabledDataSourcesFromLookup() {
        JQuickBIDataSourceRegistry registry = new JQuickBIDataSourceRegistry(
                Arrays.asList(new JQuickBIDefaultConnectorAdapter()));
        JQuickDataSourceConfig config = JQuickBITestSupport.config(
                "ds-1", JQuickDataSourceType.DATABASE, "MYSQL", false);
        registry.register(config);
        config.setEnabled(false);

        assertThrows(JQuickBIException.class, () -> registry.get("ds-1"));
        registry.remove("ds-1");
        assertEquals(0, registry.all().size());
    }
}
