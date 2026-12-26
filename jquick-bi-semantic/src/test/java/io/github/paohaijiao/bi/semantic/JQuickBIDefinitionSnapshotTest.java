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

package io.github.paohaijiao.bi.semantic;

import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.semantic.definition.JQuickBIDataSetDefinition;
import io.github.paohaijiao.bi.semantic.snapshot.JQuickBIDefinitionSnapshot;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIDefinitionSnapshotTest {

    @Test
    void snapshotIsIsolatedFromLaterDefinitionChanges() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        JQuickBIDefinitionSnapshot snapshot = JQuickBIDefinitionSnapshot.fromDefinition(definition);
        definition.addField(JQuickBITestSupport.field("extra", JQuickDataType.STRING));
        definition.setTags(Collections.singletonMap("owner", "sales"));
        assertEquals(5, snapshot.getFields().size());
        assertTrue(snapshot.getTags().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.getFields().add(JQuickBITestSupport.field("other", JQuickDataType.STRING)));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.getTags().put("owner", "finance"));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.getDimensions().clear());
    }

    @Test
    void snapshotRestoresDefinitionIdentityAndVersion() {
        JQuickBIDataSetDefinition definition = JQuickBITestSupport.definition();
        definition.setTags(Collections.singletonMap("domain", "sales"));
        JQuickBIDefinitionSnapshot snapshot = JQuickBIDefinitionSnapshot.fromDefinition(definition);
        JQuickBIDataSetDefinition restored = snapshot.toDefinition();
        assertEquals(definition.getId(), restored.getId());
        assertEquals(definition.getName(), restored.getName());
        assertEquals(definition.getDataSourceRef(), restored.getDataSourceRef());
        assertEquals(definition.getVersion(), restored.getVersion());
        assertEquals("sales", restored.getTags().get("domain"));
        assertEquals(5, restored.getFields().size());
    }
}
