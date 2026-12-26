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
package io.github.paohaijiao.bi.semantic.document;

import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.semantic.JQuickDimension;
import io.github.paohaijiao.bi.core.semantic.JQuickTimeGranularity;
import io.github.paohaijiao.bi.semantic.model.JQuickBIDimension;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 语义维度的持久化表示。
 */
@Data
public class JQuickBIDimensionDocument {

    private String name;

    private String label;

    private JQuickDataType dataType;

    private boolean timeDimension;

    private String format;

    private Map<String, String> enumValues = new LinkedHashMap<String, String>();

    private JQuickTimeGranularity timeGranularity;

    public static JQuickBIDimensionDocument fromDimension(JQuickDimension dimension) {
        JQuickBIDimensionDocument document = new JQuickBIDimensionDocument();
        document.name = dimension.getName();
        document.label = dimension.getLabel();
        document.dataType = dimension.getDataType();
        document.timeDimension = dimension.isTimeDimension();
        document.format = dimension.getFormat();
        document.enumValues = new LinkedHashMap<String, String>(dimension.getEnumValues());
        document.timeGranularity = dimension.getTimeGranularity();
        return document;
    }

    public JQuickBIDimension toDimension() {
        return new JQuickBIDimension(name, label, dataType, timeDimension, format, enumValues, timeGranularity);
    }

    public void setEnumValues(Map<String, String> enumValues) {
        this.enumValues = enumValues == null ? new LinkedHashMap<String, String>() : new LinkedHashMap<String, String>(enumValues);
    }

}
