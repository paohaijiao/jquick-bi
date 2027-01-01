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
package io.github.paohaijiao.bi.store.storage;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuthProvider;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickStorageRegistryTest {

    @Test
    void resolvesRegisteredBackendsByType() {
        assertTrue(JQuickStorageRegistry.resolve("json") instanceof JQuickJsonStorage);
        assertTrue(JQuickStorageRegistry.resolve("xml") instanceof JQuickXmlStorage);
        assertTrue(JQuickStorageRegistry.resolve("jdbc") instanceof JQuickJdbcStorage);

        Set<String> backends = new HashSet<String>();
        for (JQuickStorage storage : JQuickStorageRegistry.all()) {
            backends.add(storage.getBackendType());
        }
        assertTrue(backends.containsAll(Arrays.asList("json", "xml", "jdbc")));
    }

    @Test
    void rejectsUnknownBackend() {
        JQuickBIException failure = assertThrows(JQuickBIException.class,
                () -> JQuickStorageRegistry.resolve("unknown"));
        assertEquals(JQuickErrorCode.CONFIG_INVALID, failure.getErrorCode());
    }

    @Test
    void registersAuthAndAuditProviders() {
        assertTrue(JQuickSpiRegistry.highest(JQuickAuthProvider.class).isPresent());
        assertTrue(JQuickSpiRegistry.highest(JQuickAuditSink.class).isPresent());
        List<String> ids = new ArrayList<String>();
        for (JQuickAuthProvider provider : JQuickSpiRegistry.all(JQuickAuthProvider.class)) {
            ids.add(provider.getId());
        }
        assertTrue(ids.contains("bi-store"));
    }
}
