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

package io.github.paohaijiao.bi.data.version;

import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.data.document.JQuickBIElementDocument;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * io/github/paohaijiao/bi/data/version 包级业务测试：版本快照集合隔离。
 */
class VersionPackageTest {

    /**
     * 校验版本快照拷贝集合并保留元信息。
     */
    @Test
    void versionSnapshotCopiesCollectionsAndKeepsMetadata() {
        JQuickBICanvasVersion version = new JQuickBICanvasVersion();
        version.setVersion(3L);
        version.setName("销售看板");
        version.setPublishStatus(JQuickPublishStatus.PUBLISHED);
        version.setLayoutType(JQuickLayoutType.GRID);

        Map<String, Object> metadata = new LinkedHashMap<String, Object>();
        metadata.put("owner", "sales");
        version.setMetadata(metadata);
        metadata.put("owner", "finance");

        List<JQuickBIElementDocument> elements = new ArrayList<JQuickBIElementDocument>();
        elements.add(new JQuickBIElementDocument());
        version.setElements(elements);
        elements.clear();

        assertEquals(3L, version.getVersion());
        assertEquals("sales", version.getMetadata().get("owner"));
        assertEquals(1, version.getElements().size());
        assertEquals(JQuickPublishStatus.PUBLISHED, version.getPublishStatus());
        assertEquals(JQuickLayoutType.GRID, version.getLayoutType());

        version.setInteractions(null);
        assertTrue(version.getInteractions().isEmpty());
    }
}
