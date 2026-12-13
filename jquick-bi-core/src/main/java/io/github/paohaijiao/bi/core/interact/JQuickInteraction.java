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
package io.github.paohaijiao.bi.core.interact;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 交互协议。浏览器事件统一转换为该协议后交给服务端重新编排。
 *
 * <p>线程安全：参数映射返回不可修改视图；上下文引用为单次请求私有。</p>
 */
public class JQuickInteraction {

    private String id;

    private JQuickInteractionType type;

    private String targetId;

    private String sourceCanvasId;

    private long canvasVersion;

    private String traceId;

    private Map<String, Object> params = new LinkedHashMap<String, Object>();

    private JQuickBIContext biContext;

    private JQuickEditCommand editCommand;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickInteraction() {
    }

    /**
     * 返回交互标识。
     *
     * @return 交互标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置交互标识。
     *
     * @param id 交互标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回交互类型。
     *
     * @return 交互类型
     */
    public JQuickInteractionType getType() {
        return type;
    }

    /**
     * 设置交互类型。
     *
     * @param type 交互类型，不可为 null
     */
    public void setType(JQuickInteractionType type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互类型不能为 null");
        }
        this.type = type;
    }

    /**
     * 返回目标元素标识。
     *
     * @return 目标元素标识
     */
    public String getTargetId() {
        return targetId;
    }

    /**
     * 设置目标元素标识。
     *
     * @param targetId 目标元素标识，不可为空
     */
    public void setTargetId(String targetId) {
        if (targetId == null || targetId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互目标元素不能为空");
        }
        this.targetId = targetId;
    }

    /**
     * 返回来源画布标识。
     *
     * @return 来源画布标识
     */
    public String getSourceCanvasId() {
        return sourceCanvasId;
    }

    /**
     * 设置来源画布标识。
     *
     * @param sourceCanvasId 来源画布标识
     */
    public void setSourceCanvasId(String sourceCanvasId) {
        this.sourceCanvasId = sourceCanvasId;
    }

    /**
     * 返回来源画布版本。
     *
     * @return 画布版本
     */
    public long getCanvasVersion() {
        return canvasVersion;
    }

    /**
     * 设置来源画布版本。
     *
     * @param canvasVersion 画布版本
     */
    public void setCanvasVersion(long canvasVersion) {
        this.canvasVersion = canvasVersion;
    }

    /**
     * 返回追踪标识。
     *
     * @return 追踪标识
     */
    public String getTraceId() {
        return traceId;
    }

    /**
     * 设置追踪标识。
     *
     * @param traceId 追踪标识
     */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /**
     * 返回交互参数的不可修改视图。
     *
     * @return 交互参数
     */
    public Map<String, Object> getParams() {
        return Collections.unmodifiableMap(params);
    }

    /**
     * 设置交互参数。
     *
     * @param params 交互参数，不可为 null
     */
    public void setParams(Map<String, Object> params) {
        if (params == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互参数不能为 null");
        }
        this.params = new LinkedHashMap<String, Object>(params);
    }

    /**
     * 返回关联的 BI 上下文。
     *
     * @return BI 上下文
     */
    public JQuickBIContext getBiContext() {
        return biContext;
    }

    /**
     * 设置关联的 BI 上下文。
     *
     * @param biContext BI 上下文
     */
    public void setBiContext(JQuickBIContext biContext) {
        this.biContext = biContext;
    }

    /**
     * 返回编辑命令，仅 edit 类型携带。
     *
     * @return 编辑命令，其他类型返回 null
     */
    public JQuickEditCommand getEditCommand() {
        return editCommand;
    }

    /**
     * 设置编辑命令。
     *
     * @param editCommand 编辑命令
     */
    public void setEditCommand(JQuickEditCommand editCommand) {
        this.editCommand = editCommand;
    }
}
