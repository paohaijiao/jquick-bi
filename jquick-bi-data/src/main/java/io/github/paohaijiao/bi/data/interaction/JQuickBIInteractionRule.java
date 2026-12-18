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
package io.github.paohaijiao.bi.data.interaction;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 元素联动规则。只描述配置，不执行浏览器端事件。
 */
@Data
public class JQuickBIInteractionRule {

    private String id;

    private String sourceId;

    private String targetId;

    private JQuickInteractionType type = JQuickInteractionType.FILTER;

    private String event;

    private String paramName;

    private String targetParam;

    private boolean enabled = true;

    public JQuickBIInteractionRule() {
    }

    public JQuickBIInteractionRule(String id, String sourceId, String targetId, JQuickInteractionType type) {
        setId(id);
        setSourceId(sourceId);
        setTargetId(targetId);
        setType(type);
    }

    /**
     * 按规则生成交互协议实例。
     *
     * @param canvas       所属画布
     * @param sourceParams 源事件参数
     * @return 交互协议
     */
    public JQuickInteraction toInteraction(JQuickCanvas canvas, Map<String, Object> sourceParams) {
        if (canvas == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布不能为 null");
        }
        JQuickInteraction interaction = new JQuickInteraction();
        interaction.setId(id + ":" + UUID.randomUUID().toString());
        interaction.setType(type);
        interaction.setTargetId(targetId);
        interaction.setSourceCanvasId(canvas.getId());
        interaction.setCanvasVersion(canvas.getVersion());
        Map<String, Object> params = new LinkedHashMap<String, Object>();
        if (sourceParams != null && paramName != null && sourceParams.containsKey(paramName)) {
            params.put(targetParam == null || targetParam.isEmpty() ? paramName : targetParam, sourceParams.get(paramName));
        }
        interaction.setParams(params);
        return interaction;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "联动规则标识不能为空");
        }
        this.id = id;
    }

    public void setSourceId(String sourceId) {
        if (sourceId == null || sourceId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "联动来源元素不能为空");
        }
        this.sourceId = sourceId;
    }

    public void setTargetId(String targetId) {
        if (targetId == null || targetId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "联动目标元素不能为空");
        }
        this.targetId = targetId;
    }

    public void setType(JQuickInteractionType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互类型不能为 null");
        }
        this.type = type;
    }

}
