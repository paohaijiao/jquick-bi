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
package io.github.paohaijiao.bi.designer.placement;

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickDragState;
import io.github.paohaijiao.bi.core.interact.JQuickEditCommand;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandFactory;
import io.github.paohaijiao.bi.designer.command.JQuickBIEditCommandStack;
import io.github.paohaijiao.bi.designer.state.JQuickBIDragStateMachine;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 拖拽会话。管理状态迁移、本地预览与提交回退。
 *
 * <p>线程安全：实例由单次拖拽持有，不保证并发调用安全。</p>
 */
public final class JQuickBIDragSession {

    private final JQuickCanvas canvas;

    private final JQuickBIContext context;

    private final JQuickBIEditCommandStack commandStack;

    private final JQuickBIDragStateMachine stateMachine = new JQuickBIDragStateMachine();

    private final JQuickBIDragPreview preview = new JQuickBIDragPreview();

    private final JQuickLayoutType layoutType;

    private String elementId;

    private String parentId;

    private long canvasVersion;

    /**
     * 创建拖拽会话
     */
    public JQuickBIDragSession(JQuickCanvas canvas, JQuickBIContext context, JQuickBIEditCommandStack commandStack, JQuickLayoutType layoutType) {
        if (canvas == null || context == null || commandStack == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "会话参数不能为 null");
        }
        this.canvas = canvas;
        this.context = context;
        this.commandStack = commandStack;
        this.layoutType = layoutType;
    }

    /**
     * 开始拖拽
     */
    public void start(String elementId, String parentId, long expectedVersion) {
        JQuickBIPlacementValidator.validateVersion(canvas, expectedVersion);
        JQuickBIPlacementValidator.validateNesting(canvas, elementId, parentId);
        stateMachine.start();
        this.elementId = elementId;
        this.parentId = parentId;
        this.canvasVersion = canvas.getVersion();
        preview.begin(JQuickBIEditCommandFactory.snapshot(canvas));
    }

    /**
     * 更新本地预览，不访问服务端
     */
    public void preview(String elementId, Map<String, Object> spec) {
        requireDragging();
        preview.change(elementId, spec);
    }

    /**
     * 按布局策略吸附并预览移动
     */
    public void previewMove(String elementId, int x, int y) {
        requireDragging();
        JQuickCanvasElement element = canvas.getElement(elementId);
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "画布元素不存在: " + elementId);
        }
        int[] snapped = JQuickBIPlacementValidator.snap(x, y, layoutType);
        Map<String, Object> spec = JQuickBIEditCommandFactory.spec(element);
        spec.put("x", snapped[0]);
        spec.put("y", snapped[1]);
        preview.change(elementId, spec);
    }

    /**
     * 提交命令。失败时回退预览并进入回退状态
     */
    public JQuickEditCommand commit(JQuickEditCommand command) {
        if (command == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编辑命令不能为 null");
        }
        if (stateMachine.getState() != JQuickDragState.DRAGGING) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "拖拽未处于可提交状态");
        }
        stateMachine.drop();
        try {
            JQuickEditCommand committed = commandStack.execute(command);
            stateMachine.commit();
            preview.clear();
            return committed;
        } catch (RuntimeException failure) {
            String reason = failure.getMessage() == null ? "编辑提交失败" : failure.getMessage();
            stateMachine.reject(reason);
            preview.rollback();
            stateMachine.rollback(reason);
            throw failure;
        }
    }

    /**
     * 拒绝放置并回退预览。
     *
     * @param reason 拒绝原因
     * @throws JQuickBIException 状态非法
     */
    public void reject(String reason) {
        stateMachine.reject(reason);
        preview.rollback();
        stateMachine.rollback(reason);
    }

    /**
     * 返回状态机。
     *
     * @return 状态机
     */
    public JQuickBIDragStateMachine stateMachine() {
        return stateMachine;
    }

    /**
     * 返回预览。
     *
     * @return 预览
     */
    public JQuickBIDragPreview preview() {
        return preview;
    }

    /**
     * 返回会话携带的 BI 上下文。
     *
     * @return BI 上下文
     */
    public JQuickBIContext context() {
        return context;
    }

    /**
     * 返回画布版本。
     *
     * @return 画布版本
     */
    public long canvasVersion() {
        return canvasVersion;
    }

    /**
     * 返回当前元素标识。
     *
     * @return 元素标识
     */
    public String elementId() {
        return elementId;
    }

    /**
     * 返回当前父元素标识。
     *
     * @return 父元素标识，可能为空
     */
    public String parentId() {
        return parentId;
    }

    private void requireDragging() {
        if (stateMachine.getState() != JQuickDragState.DRAGGING) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "拖拽未开始，不能更新预览");
        }
    }
}
