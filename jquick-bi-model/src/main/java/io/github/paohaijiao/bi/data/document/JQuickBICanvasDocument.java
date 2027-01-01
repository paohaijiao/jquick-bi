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
package io.github.paohaijiao.bi.data.document;

import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.data.version.JQuickBICanvasVersion;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 画布的持久化文档表示。
 */
@Data
public class JQuickBICanvasDocument {

    private String id;

    private String name;

    private int width;

    private int height;

    private String background;

    private String themeRef;

    private long version;

    private JQuickPublishStatus publishStatus;

    private long publishedAt;

    private String author;

    private long createdAt;

    private long updatedAt;

    private JQuickLayoutType layoutType;

    private Map<String, Object> metadata = new LinkedHashMap<String, Object>();

    private List<JQuickBIElementDocument> elements = new ArrayList<JQuickBIElementDocument>();

    private List<JQuickBIInteractionRuleDocument> interactions = new ArrayList<JQuickBIInteractionRuleDocument>();

    private List<JQuickBICanvasVersion> versions = new ArrayList<JQuickBICanvasVersion>();

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(metadata);
    }

    public void setElements(List<JQuickBIElementDocument> elements) {
        this.elements = elements == null ? new ArrayList<JQuickBIElementDocument>() : new ArrayList<JQuickBIElementDocument>(elements);
    }

    public void setInteractions(List<JQuickBIInteractionRuleDocument> interactions) {
        this.interactions = interactions == null ? new ArrayList<JQuickBIInteractionRuleDocument>() : new ArrayList<JQuickBIInteractionRuleDocument>(interactions);
    }

    public void setVersions(List<JQuickBICanvasVersion> versions) {
        this.versions = versions == null ? new ArrayList<JQuickBICanvasVersion>() : new ArrayList<JQuickBICanvasVersion>(versions);
    }
}
