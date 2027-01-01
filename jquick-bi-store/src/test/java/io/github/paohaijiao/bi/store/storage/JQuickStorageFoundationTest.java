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

package io.github.paohaijiao.bi.store.storage;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickStorageFoundationTest {

    @TempDir
    Path tempDir;

    @Test
    void keysValidateSegmentsAndProduceStableNames() {
        assertEquals("销售2026", JQuickStoreKeys.validate("销售2026", "原始片段"));
        assertEquals("c1@v3", JQuickStoreKeys.versionKey("c1", 3));
        assertEquals("c1@meta", JQuickStoreKeys.metaKey("c1"));

        String encoded = JQuickStoreKeys.encode("销售 2026");
        assertEquals("销售 2026", JQuickStoreKeys.decode(encoded));
        assertFalse(encoded.contains("/"));

        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> JQuickStoreKeys.validate("  ", "命名空间"))
                        .getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> JQuickStoreKeys.validate("../c1", "文档键"))
                        .getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> JQuickStoreKeys.validate("a/b", "文档键"))
                        .getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickStoreKeys.validate(new String(new char[201]).replace('\0', 'a'), "文档键"))
                        .getErrorCode());
        assertEquals(JQuickErrorCode.STORAGE_FAILED,
                assertThrows(JQuickBIException.class, () -> JQuickStoreKeys.decode("%%%"))
                        .getErrorCode());
    }

    @Test
    void documentValidatorRejectsMalformedInput() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickDocumentValidator.validate("canvas", "c1", null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickDocumentValidator.validateVersion(0)).getErrorCode());
        JQuickDocumentValidator.validateVersion(1);
        JQuickDocumentValidator.validate("canvas", "c1", document("title", "看板"));
    }

    @Test
    void backupValidationChecksKindVersionAndEntries() {
        JQuickStoreBackup.Entry entry = JQuickStoreBackup.entry("canvas", "c1", document("title", "看板"));
        JQuickStoreBackup backup = new JQuickStoreBackup(Collections.singletonList(entry));
        JQuickStoreBackup.validate(backup);

        backup.setVersion(99);
        assertEquals(JQuickErrorCode.STORAGE_FAILED,
                assertThrows(JQuickBIException.class, () -> JQuickStoreBackup.validate(backup)).getErrorCode());

        backup.setVersion(JQuickStoreBackup.CURRENT_VERSION);
        backup.setKind("other");
        assertThrows(JQuickBIException.class, () -> JQuickStoreBackup.validate(backup));
        backup.setKind(JQuickStoreBackup.KIND);
        backup.setEntries(Arrays.asList((JQuickStoreBackup.Entry) null));
        assertThrows(JQuickBIException.class, () -> JQuickStoreBackup.validate(backup));

        backup.setEntries(null);
        assertTrue(backup.getEntries().isEmpty());
    }

    @Test
    void fileSupportWritesAndReplacesDirectoryContents() throws Exception {
        File target = tempDir.resolve("store").toFile();
        JQuickFileSupport.writeAtomic(target, "first");
        assertEquals("first", JQuickFileSupport.readText(target));

        JQuickFileSupport.writeAtomic(target, "second");
        assertEquals("second", JQuickFileSupport.readText(target));

        List<JQuickStoreBackup.Entry> entries = Arrays.asList(
                JQuickStoreBackup.entry("canvas", "c1", document("title", "看板一")),
                JQuickStoreBackup.entry("canvas", "c2", document("title", "看板二")));
        JQuickFileSupport.replaceDirectory(target, entries, (directory, entry) ->
                JQuickFileSupport.writeAtomic(new File(directory, entry.getNamespace() + "-" + entry.getKey()),
                        JQuickDocumentCodec.toJson(entry.getContent())));

        String[] files = target.list();
        assertTrue(files != null && files.length == 2);
        assertTrue(new String(Files.readAllBytes(
                new File(target, "canvas-c1").toPath()), StandardCharsets.UTF_8).contains("看板一"));
        JQuickFileSupport.deleteRecursively(target);
        assertFalse(target.exists());
    }

    private static Map<String, Object> document(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return result;
    }
}
