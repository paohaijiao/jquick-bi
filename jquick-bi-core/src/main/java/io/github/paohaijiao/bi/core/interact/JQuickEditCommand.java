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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 画布编辑命令。携带变更前后值、画布版本、操作者与时间戳，可序列化后经交互协议提交。
 *
 * <p>线程安全：值映射返回不可修改视图。</p>
 */
public class JQuickEditCommand {

    private String id;

    private JQuickEditCommandType commandType;

    private String canvasId;

    private String elementId;

    private String parentId;

    private int index;

    private Map<String, Object> beforeValue = new LinkedHashMap<String, Object>();

    private Map<String, Object> afterValue = new LinkedHashMap<String, Object>();

    private long canvasVersion;

    private String operator;

    private long timestamp;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickEditCommand() {
    }

    /**
     * 返回命令标识。
     *
     * @return 命令标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置命令标识。
     *
     * @param id 命令标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回命令类型。
     *
     * @return 命令类型
     */
    public JQuickEditCommandType getCommandType() {
        return commandType;
    }

    /**
     * 设置命令类型。
     *
     * @param commandType 命令类型，不可为 null
     */
    public void setCommandType(JQuickEditCommandType commandType) {
        if (commandType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令类型不能为 null");
        }
        this.commandType = commandType;
    }

    /**
     * 返回画布标识。
     *
     * @return 画布标识
     */
    public String getCanvasId() {
        return canvasId;
    }

    /**
     * 设置画布标识。
     *
     * @param canvasId 画布标识，不可为空
     */
    public void setCanvasId(String canvasId) {
        if (canvasId == null || canvasId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布标识不能为空");
        }
        this.canvasId = canvasId;
    }

    /**
     * 返回目标元素标识。
     *
     * @return 元素标识
     */
    public String getElementId() {
        return elementId;
    }

    /**
     * 设置目标元素标识。
     *
     * @param elementId 元素标识，不可为空
     */
    public void setElementId(String elementId) {
        if (elementId == null || elementId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "目标元素标识不能为空");
        }
        this.elementId = elementId;
    }

    /**
     * 返回嵌套目标父元素标识。
     *
     * @return 父元素标识，根级放置返回 null
     */
    public String getParentId() {
        return parentId;
    }

    /**
     * 设置嵌套目标父元素标识。
     *
     * @param parentId 父元素标识
     */
    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    /**
     * 返回排序目标位置。
     *
     * @return 目标位置
     */
    public int getIndex() {
        return index;
    }

    /**
     * 设置排序目标位置。
     *
     * @param index 目标位置，不可为负
     */
    public void setIndex(int index) {
        if (index < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "排序位置不能为负数: " + index);
        }
        this.index = index;
    }

    /**
     * 返回变更前值的不可修改视图。
     *
     * @return 变更前值
     */
    public Map<String, Object> getBeforeValue() {
        return Collections.unmodifiableMap(beforeValue);
    }

    /**
     * 设置变更前值。
     *
     * @param beforeValue 变更前值，不可为 null
     */
    public void setBeforeValue(Map<String, Object> beforeValue) {
        if (beforeValue == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "变更前值不能为 null");
        }
        this.beforeValue = new LinkedHashMap<String, Object>(beforeValue);
    }

    /**
     * 返回变更后值的不可修改视图。
     *
     * @return 变更后值
     */
    public Map<String, Object> getAfterValue() {
        return Collections.unmodifiableMap(afterValue);
    }

    /**
     * 设置变更后值。
     *
     * @param afterValue 变更后值，不可为 null
     */
    public void setAfterValue(Map<String, Object> afterValue) {
        if (afterValue == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "变更后值不能为 null");
        }
        this.afterValue = new LinkedHashMap<String, Object>(afterValue);
    }

    /**
     * 返回命令携带的画布版本。
     *
     * @return 画布版本
     */
    public long getCanvasVersion() {
        return canvasVersion;
    }

    /**
     * 设置命令携带的画布版本。
     *
     * @param canvasVersion 画布版本，不可为负
     */
    public void setCanvasVersion(long canvasVersion) {
        if (canvasVersion < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "画布版本不能为负数");
        }
        this.canvasVersion = canvasVersion;
    }

    /**
     * 返回操作者标识。
     *
     * @return 操作者标识
     */
    public String getOperator() {
        return operator;
    }

    /**
     * 设置操作者标识。
     *
     * @param operator 操作者标识
     */
    public void setOperator(String operator) {
        this.operator = operator;
    }

    /**
     * 返回命令产生时间。
     *
     * @return 时间戳，Epoch 毫秒
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * 设置命令产生时间。
     *
     * @param timestamp 时间戳，Epoch 毫秒
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
