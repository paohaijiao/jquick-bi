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
package io.github.paohaijiao.bi.data.canvas;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.spi.element.JQuickCanvasElementFactory;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;
import io.github.paohaijiao.bi.data.document.JQuickBIElementDocument;

import java.util.Map;

/**
 * 画布元素构造实现。编辑态提交描述，数据模块构造领域元素。
 */
@Priority(100)
public final class JQuickBIDataCanvasElementFactory implements JQuickCanvasElementFactory {

    @Override
    public String getId() {
        return "jquick-data-canvas-element-factory";
    }

    @Override
    public JQuickCanvasElement create(Map<String, Object> spec) {
        if (spec == null || spec.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素描述不能为空");
        }
        JQuickBIElementDocument document = JQuickJsonUtils.fromJson(JQuickJsonUtils.toJson(spec), JQuickBIElementDocument.class);
        if (document == null || document.getId() == null || document.getElementType() == null) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "元素描述缺少标识或类型");
        }
        return document.toElement();
    }
}
