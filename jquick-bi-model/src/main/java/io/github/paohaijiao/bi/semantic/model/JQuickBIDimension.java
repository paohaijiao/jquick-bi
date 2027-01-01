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
package io.github.paohaijiao.bi.semantic.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.core.semantic.JQuickDimension;
import io.github.paohaijiao.bi.core.semantic.JQuickTimeGranularity;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 语义维度实现。
 */
@Data
public class JQuickBIDimension implements JQuickDimension {

    private String name;

    private String label;

    private JQuickDataType dataType;

    private boolean timeDimension;

    private String format;

    private Map<String, String> enumValues = new LinkedHashMap<String, String>();

    private JQuickTimeGranularity timeGranularity;

    public JQuickBIDimension() {
    }

    public JQuickBIDimension(String name, String label, JQuickDataType dataType) {
        this(name, label, dataType, false, null, null, null);
    }

    public JQuickBIDimension(String name, String label, JQuickDataType dataType, boolean timeDimension, String format, Map<String, String> enumValues, JQuickTimeGranularity timeGranularity) {
        setName(name);
        this.label = label;
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "维度数据类型不能为 null");
        }
        this.dataType = dataType;
        this.timeDimension = timeDimension;
        this.format = format;
        setEnumValues(enumValues);
        this.timeGranularity = timeGranularity;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "维度字段名不能为空");
        }
        this.name = name;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public JQuickDataType getDataType() {
        return dataType;
    }

    public void setDataType(JQuickDataType dataType) {
        if (dataType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "维度数据类型不能为 null");
        }
        this.dataType = dataType;
    }

    @Override
    public boolean isTimeDimension() {
        return timeDimension;
    }

    @Override
    public String getFormat() {
        return format;
    }

    @Override
    public Map<String, String> getEnumValues() {
        return Collections.unmodifiableMap(enumValues);
    }

    public void setEnumValues(Map<String, String> enumValues) {
        this.enumValues = enumValues == null ? new LinkedHashMap<String, String>() : new LinkedHashMap<String, String>(enumValues);
    }

    @Override
    public JQuickTimeGranularity getTimeGranularity() {
        return timeGranularity;
    }

}
