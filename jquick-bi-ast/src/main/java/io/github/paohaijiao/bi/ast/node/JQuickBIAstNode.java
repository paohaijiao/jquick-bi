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
package io.github.paohaijiao.bi.ast.node;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * AST 节点基类，提供树的挂接、查找、遍历与克隆入口。
 */
@Data
public abstract class JQuickBIAstNode implements JQuickHtmlNode {

    private final List<JQuickBIAstNode> children = new ArrayList<JQuickBIAstNode>();

    private JQuickBIAstNode parent;

    @Override
    public void render(StringBuilder out) {
        if (out == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "输出缓冲区不能为 null");
        }
        io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializer.render(this, out, context(), io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializerConfig.defaultConfig());
    }

    /**
     * 返回节点绑定的 BI 上下文，没有绑定返回 null
     */
    protected io.github.paohaijiao.bi.core.context.JQuickBIContext context() {
        return null;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        render(out);
        return out.toString();
    }

    /**
     * 返回格式化后的字符串
     */
    public String toPrettyString() {
        StringBuilder out = new StringBuilder();
        io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializer.render(this, out, context(),
                io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializerConfig.builder()
                        .pretty(true).build());
        return out.toString();
    }

    @Override
    public abstract String getNodeName();

    /**
     * 返回子节点不可修改视图
     */
    public List<JQuickBIAstNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /**
     * 追加子节点
     */
    public JQuickBIAstNode appendChild(JQuickBIAstNode child) {
        if (child == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "子节点不能为 null");
        }
        if (child == this) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "节点不能挂到自身");
        }
        if (isAncestorOf(child)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "节点不能形成循环嵌套");
        }
        beforeAppend(child);
        child.parent = this;
        children.add(child);
        return this;
    }

    /**
     * 把当前节点挂到目标父节点
     */
    public JQuickBIAstNode appendTo(JQuickBIAstNode target) {
        if (target == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "目标父节点不能为 null");
        }
        target.appendChild(this);
        return this;
    }

    /**
     * 在参照节点之前插入子节点。参照节点不存在时追加到末尾
     */
    public JQuickBIAstNode insertBefore(JQuickBIAstNode child, JQuickBIAstNode reference) {
        if (child == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "子节点不能为 null");
        }
        if (child == this || isAncestorOf(child)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "节点不能形成循环嵌套");
        }
        beforeAppend(child);
        int index = children.indexOf(reference);
        child.parent = this;
        if (index < 0) {
            children.add(child);
        } else {
            children.add(index, child);
        }
        return this;
    }

    /**
     * 从父节点移除当前节点。
     *
     * @return 当前节点
     */
    public JQuickBIAstNode remove() {
        if (parent != null) {
            parent.removeChild(this);
        }
        return this;
    }

    /**
     * 移除指定子节点
     */
    public JQuickBIAstNode removeChild(JQuickBIAstNode child) {
        if (child == null) {
            return null;
        }
        int index = children.indexOf(child);
        if (index < 0) {
            return null;
        }
        children.remove(index);
        child.parent = null;
        return child;
    }

    /**
     * 按标签名查找后代节点
     */
    public List<JQuickBIAstNode> findByTag(String tagName) {
        final List<JQuickBIAstNode> result = new ArrayList<JQuickBIAstNode>();
        final String expected = tagName == null ? null : tagName.toLowerCase();
        traverse(node -> {
            if (expected != null && expected.equals(node.getNodeName().toLowerCase())) {
                result.add(node);
            }
        });
        return Collections.unmodifiableList(result);
    }

    /**
     * 按 class 查找后代节点
     */
    public List<JQuickBIAstNode> findByClass(String className) {
        final List<JQuickBIAstNode> result = new ArrayList<JQuickBIAstNode>();
        final String expected = className == null ? null : className.trim();
        traverse(node -> {
            if (expected == null || expected.isEmpty() || !(node instanceof JQuickBIAstElement)) {
                return;
            }
            Object value = ((JQuickBIAstElement) node).getAttribute("class");
            if (value == null) {
                return;
            }
            for (String candidate : String.valueOf(value).split("\\s+")) {
                if (expected.equals(candidate)) {
                    result.add(node);
                    break;
                }
            }
        });
        return Collections.unmodifiableList(result);
    }

    /**
     * 按 id 查找后代节点
     */
    public JQuickBIAstNode findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        for (JQuickBIAstNode child : children) {
            if (child instanceof JQuickBIAstElement
                    && id.equals(((JQuickBIAstElement) child).getAttribute("id"))) {
                return child;
            }
            JQuickBIAstNode found = child.findById(id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /**
     * 深度优先遍历当前节点及后代节点
     */
    public void traverse(Consumer<JQuickBIAstNode> visitor) {
        if (visitor == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "遍历回调不能为 null");
        }
        visitor.accept(this);
        for (JQuickBIAstNode child : new ArrayList<JQuickBIAstNode>(children)) {
            child.traverse(visitor);
        }
    }

    /**
     * 复制节点及其子树
     */
    public abstract JQuickBIAstNode clone();

    /**
     * 复制全部子节点到目标节点
     */
    protected void cloneChildrenTo(JQuickBIAstNode target) {
        for (JQuickBIAstNode child : children) {
            target.appendChild(child.clone());
        }
    }

    /**
     * 追加子节点前的校验扩展点
     */
    protected void beforeAppend(JQuickBIAstNode child) {
    }

    private boolean isAncestorOf(JQuickBIAstNode node) {
        JQuickBIAstNode cursor = node;
        while (cursor != null) {
            if (cursor == this) {
                return true;
            }
            cursor = cursor.parent;
        }
        return false;
    }
}
