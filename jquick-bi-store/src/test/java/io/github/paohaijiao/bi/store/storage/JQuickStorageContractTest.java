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
import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.version.JQuickVersionedStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickStorageContractTest {

    @TempDir
    Path tempDir;

    @Test
    void allBackendsSupportSaveLoadDeleteListAndNamespaceIsolation() {
        for (JQuickStorage storage : storages()) {
            Map<String, Object> document = document(
                    "title", "销售看板",
                    "version", 1,
                    "enabled", true,
                    "tags", Arrays.asList("sales", "2026"));

            assertFalse(storage.exists("canvas", "c1"));
            storage.save("canvas", "c1", document);
            assertTrue(storage.exists("canvas", "c1"));
            assertEquals(document, storage.load("canvas", "c1"));
            assertEquals(Arrays.asList("c1"), storage.list("canvas"));
            assertTrue(storage.list("semantic").isEmpty());

            storage.save("semantic", "c1", document("title", "语义定义"));
            assertEquals("销售看板", storage.load("canvas", "c1").get("title"));
            assertEquals("语义定义", storage.load("semantic", "c1").get("title"));

            storage.delete("canvas", "c1");
            assertNull(storage.load("canvas", "c1"));
            assertFalse(storage.exists("canvas", "c1"));
            assertTrue(storage.exists("semantic", "c1"));
        }
    }

    @Test
    void backupAndRestoreWorkAcrossBackends() {
        List<JQuickStorage> backends = storages();
        JQuickStorage source = backends.get(0);
        source.save("canvas", "c1", document("title", "看板一", "nested",
                document("owner", "张三", "active", false)));
        source.save("canvas", "c2", document("title", "看板二"));
        source.save("auth.user", "u1", document("username", "alice", "enabled", true));

        String backup = source.backup();
        for (int i = 1; i < backends.size(); i++) {
            JQuickStorage target = backends.get(i);
            target.restore(backup);
            assertTrue(target.exists("canvas", "c1"));
            assertTrue(target.exists("canvas", "c2"));
            assertTrue(target.exists("auth.user", "u1"));
            assertEquals(source.load("canvas", "c1"), target.load("canvas", "c1"));
            assertEquals(source.load("auth.user", "u1"), target.load("auth.user", "u1"));
        }

        targetRestoreIsAtomic(backends.get(1), backup);
    }

    @Test
    void versionStoreRejectsConflictsAndSupportsPublishAndRollback() {
        for (JQuickStorage storage : storages()) {
            JQuickVersionedStore versions = new JQuickVersionedStore(storage);
            assertEquals(1L, versions.save("canvas", "c1", 1, document("title", "v1"), null));
            assertEquals(2L, versions.save("canvas", "c1", 2, document("title", "v2"), 1L));

            JQuickBIException conflict = assertThrows(JQuickBIException.class,
                    () -> versions.save("canvas", "c1", 3, document("title", "wrong"), 1L));
            assertEquals(JQuickErrorCode.STORAGE_VERSION_CONFLICT, conflict.getErrorCode());

            assertEquals(Arrays.asList(1L, 2L), versions.versions("canvas", "c1"));
            assertEquals("v2", versions.loadCurrent("canvas", "c1").get("title"));

            versions.publish("canvas", "c1", 2);
            assertEquals(Long.valueOf(2L), versions.publishedVersion("canvas", "c1"));

            Map<String, Object> restored = versions.rollback("canvas", "c1", 1, 3, 2L);
            assertEquals("v1", restored.get("title"));
            assertEquals("v1", versions.loadCurrent("canvas", "c1").get("title"));
            assertEquals(Arrays.asList(1L, 2L, 3L), versions.versions("canvas", "c1"));
            assertNotNull(versions.info("canvas", "c1"));
        }
    }

    @Test
    void customPolicyCanRejectReferences() {
        for (JQuickStorage storage : storages()) {
            JQuickVersionedStore versions = new JQuickVersionedStore(storage,
                    (namespace, id, version, document, backend) -> {
                        Object parent = document.get("parentId");
                        if (parent != null && !backend.exists(namespace, String.valueOf(parent))) {
                            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                                    "引用不存在: " + parent);
                        }
                    });
            assertThrows(JQuickBIException.class,
                    () -> versions.save("canvas", "c1", 1, document("parentId", "missing"), null));
            storage.save("canvas", "root", document("title", "root"));
            assertEquals(1L, versions.save("canvas", "c1", 1, document("parentId", "root"), null));
        }
    }

    @Test
    void rejectsInvalidArgumentsAndBackups() {
        JQuickStorage storage = storages().get(0);
        assertThrows(JQuickBIException.class,
                () -> storage.save(null, "c1", document("title", "x")));
        assertThrows(JQuickBIException.class,
                () -> storage.save("canvas", "../c1", document("title", "x")));
        assertThrows(JQuickBIException.class,
                () -> storage.save("canvas", "c1", null));
        JQuickBIException invalidBackup = assertThrows(JQuickBIException.class,
                () -> storage.restore("{}"));
        assertEquals(JQuickErrorCode.STORAGE_FAILED, invalidBackup.getErrorCode());
    }

    private void targetRestoreIsAtomic(JQuickStorage storage, String validBackup) {
        String before = storage.backup();
        assertThrows(JQuickBIException.class, () -> storage.restore("{}"));
        assertEquals(before, storage.backup());
        storage.restore(validBackup);
        assertTrue(storage.exists("canvas", "c1"));
    }

    private List<JQuickStorage> storages() {
        List<JQuickStorage> result = new ArrayList<JQuickStorage>();
        result.add(new JQuickJsonStorage(tempDir.resolve("json").toFile()));
        result.add(new JQuickXmlStorage(tempDir.resolve("xml").toFile()));
        result.add(new JQuickJdbcStorage(
                "jdbc:h2:mem:bi_store_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", ""));
        return result;
    }

    private static Map<String, Object> document(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }
}
