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
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;

import java.util.*;

/**
 * 交互处理结果。局部刷新返回 AST 节点片段，重定向与状态更新返回对应描述。
 *
 * <p>线程安全：节点与状态映射返回不可修改视图。</p>
 */
public class JQuickInteractionResult {

    private String id;

    private JQuickInteractionStatus status;

    private List<JQuickHtmlNode> nodes = new ArrayList<JQuickHtmlNode>();

    private String redirectUrl;

    private Map<String, Object> stateUpdates = new LinkedHashMap<String, Object>();

    private String message;

    private String traceId;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickInteractionResult() {
    }

    /**
     * 返回处理结果标识。
     *
     * @return 结果标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置处理结果标识。
     *
     * @param id 结果标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回处理结果状态。
     *
     * @return 状态
     */
    public JQuickInteractionStatus getStatus() {
        return status;
    }

    /**
     * 设置处理结果状态。
     *
     * @param status 状态，不可为 null
     */
    public void setStatus(JQuickInteractionStatus status) {
        if (status == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互结果状态不能为 null");
        }
        this.status = status;
    }

    /**
     * 返回局部 AST 节点的不可修改视图。
     *
     * @return AST 节点清单
     */
    public List<JQuickHtmlNode> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    /**
     * 设置局部 AST 节点。
     *
     * @param nodes AST 节点清单，不可为 null
     */
    public void setNodes(List<JQuickHtmlNode> nodes) {
        if (nodes == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互结果节点不能为 null");
        }
        this.nodes = new ArrayList<JQuickHtmlNode>(nodes);
    }

    /**
     * 返回重定向地址。
     *
     * @return 重定向地址
     */
    public String getRedirectUrl() {
        return redirectUrl;
    }

    /**
     * 设置重定向地址。
     *
     * @param redirectUrl 重定向地址
     */
    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    /**
     * 返回状态更新的不可修改视图。
     *
     * @return 状态更新映射
     */
    public Map<String, Object> getStateUpdates() {
        return Collections.unmodifiableMap(stateUpdates);
    }

    /**
     * 设置状态更新映射。
     *
     * @param stateUpdates 状态更新映射，不可为 null
     */
    public void setStateUpdates(Map<String, Object> stateUpdates) {
        if (stateUpdates == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "状态更新映射不能为 null");
        }
        this.stateUpdates = new LinkedHashMap<String, Object>(stateUpdates);
    }

    /**
     * 返回可定位的结果描述。
     *
     * @return 结果描述
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置结果描述。
     *
     * @param message 结果描述
     */
    public void setMessage(String message) {
        this.message = message;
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
}
