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

import io.github.paohaijiao.bi.core.canvas.JQuickCanvas;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;
import io.github.paohaijiao.bi.core.event.JQuickDomainEvent;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.layout.JQuickLayoutType;
import io.github.paohaijiao.bi.core.layout.JQuickRect;
import io.github.paohaijiao.bi.data.document.JQuickBICanvasDocument;
import io.github.paohaijiao.bi.data.document.JQuickBIElementDocument;
import io.github.paohaijiao.bi.data.document.JQuickBIInteractionRuleDocument;
import io.github.paohaijiao.bi.data.event.JQuickBIDomainEventType;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionConfig;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import io.github.paohaijiao.bi.data.version.JQuickBICanvasVersion;
import lombok.Data;

import java.util.*;

/**
 * 画布聚合根。维护元素结构、版本、发布状态与领域事件。
 */
@Data
public class JQuickBICanvas implements JQuickCanvas {

    private final Map<String, JQuickBICanvasElement> elements = new LinkedHashMap<String, JQuickBICanvasElement>();

    private final JQuickBIInteractionConfig interactionConfig = new JQuickBIInteractionConfig();

    private final List<JQuickBICanvasVersion> versions = new ArrayList<JQuickBICanvasVersion>();

    private final List<JQuickDomainEvent> pendingEvents = new ArrayList<JQuickDomainEvent>();

    private String id;

    private String name;

    private int width = 1;

    private int height = 1;

    private String background;

    private String themeRef;

    private long version;

    private JQuickPublishStatus publishStatus = JQuickPublishStatus.DRAFT;

    private long publishedAt;

    private String author;

    private long createdAt;

    private long updatedAt;

    private JQuickLayoutType layoutType = JQuickLayoutType.ABSOLUTE;

    private Map<String, Object> metadata = new LinkedHashMap<String, Object>();

    public JQuickBICanvas() {
    }

    public JQuickBICanvas(String id, String name, int width, int height) {
        this(id, name, width, height, null, null, JQuickLayoutType.ABSOLUTE);
    }

    public JQuickBICanvas(String id, String name, int width, int height, String background, String themeRef, JQuickLayoutType layoutType) {
        setId(id);
        setName(name);
        setWidth(width);
        setHeight(height);
        this.background = background;
        this.themeRef = themeRef;
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        setLayoutType(layoutType);
    }

    /**
     * 从持久化文档还原画布。
     *
     * @param document 画布文档，不可为 null
     * @return 还原后的画布
     */
    public static JQuickBICanvas fromDocument(JQuickBICanvasDocument document) {
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布文档不能为 null");
        }
        JQuickBICanvas canvas = new JQuickBICanvas();
        canvas.setId(document.getId());
        canvas.setName(document.getName());
        canvas.setWidth(document.getWidth());
        canvas.setHeight(document.getHeight());
        canvas.setBackground(document.getBackground());
        canvas.setThemeRef(document.getThemeRef());
        canvas.setVersion(document.getVersion());
        canvas.setPublishStatus(document.getPublishStatus());
        canvas.setPublishedAt(document.getPublishedAt());
        canvas.setAuthor(document.getAuthor());
        canvas.setCreatedAt(document.getCreatedAt());
        canvas.setUpdatedAt(document.getUpdatedAt());
        canvas.setLayoutType(document.getLayoutType());
        canvas.setMetadata(document.getMetadata());
        for (JQuickBIElementDocument elementDocument : document.getElements()) {
            JQuickBICanvasElement element = elementDocument.toElement();
            canvas.elements.put(element.getId(), element);
        }
        for (JQuickBICanvasElement element : canvas.elements.values()) {
            canvas.validateParent(element);
        }
        for (JQuickBIInteractionRuleDocument ruleDocument : document.getInteractions()) {
            canvas.interactionConfig.addRule(ruleDocument.toRule());
        }
        canvas.versions.addAll(document.getVersions());
        return canvas;
    }

    private static JQuickBICanvasElement requireDataElement(JQuickCanvasElement element) {
        if (!(element instanceof JQuickBICanvasElement)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "仅支持数据模块的元素实现");
        }
        return (JQuickBICanvasElement) element;
    }

    private static boolean equal(String first, String second) {
        return first == null ? second == null : first.equals(second);
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布标识不能为空");
        }
        this.id = id;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "画布名称不能为空");
        }
        this.name = name;
    }

    @Override
    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        if (width <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "画布宽度必须大于 0: " + width);
        }
        this.width = width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        if (height <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "画布高度必须大于 0: " + height);
        }
        this.height = height;
    }

    @Override
    public String getBackground() {
        return background;
    }

    @Override
    public String getThemeRef() {
        return themeRef;
    }

    @Override
    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        if (version < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "版本号不能为负数: " + version);
        }
        this.version = version;
    }

    @Override
    public JQuickPublishStatus getPublishStatus() {
        return publishStatus;
    }

    public void setPublishStatus(JQuickPublishStatus publishStatus) {
        if (publishStatus == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "发布状态不能为 null");
        }
        this.publishStatus = publishStatus;
    }

    @Override
    public long getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(long publishedAt) {
        if (publishedAt < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "发布时间不能为负数: " + publishedAt);
        }
        this.publishedAt = publishedAt;
    }

    public void setCreatedAt(long createdAt) {
        if (createdAt < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "创建时间不能为负数: " + createdAt);
        }
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(long updatedAt) {
        if (updatedAt < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "更新时间不能为负数: " + updatedAt);
        }
        this.updatedAt = updatedAt;
    }

    public void setLayoutType(JQuickLayoutType layoutType) {
        if (layoutType == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "布局类型不能为 null");
        }
        this.layoutType = layoutType;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return Collections.unmodifiableMap(metadata);
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata == null
                ? new LinkedHashMap<String, Object>()
                : new LinkedHashMap<String, Object>(metadata);
    }

    public void setMetadataValue(String key, Object value) {
        if (key == null || key.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元信息键不能为空");
        }
        metadata.put(key, value);
    }

    @Override
    public List<JQuickCanvasElement> getElements() {
        return Collections.unmodifiableList(new ArrayList<JQuickCanvasElement>(elements.values()));
    }

    @Override
    public JQuickBICanvasElement getElement(String id) {
        return elements.get(id);
    }

    @Override
    public void addElement(JQuickCanvasElement element) {
        if (!(element instanceof JQuickBICanvasElement)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "仅支持数据模块的元素实现");
        }
        JQuickBICanvasElement candidate = (JQuickBICanvasElement) element;
        if (elements.containsKey(candidate.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_ELEMENT_DUPLICATE,
                    "画布元素标识重复: " + candidate.getId());
        }
        validateParent(candidate);
        elements.put(candidate.getId(), candidate);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_ADDED, candidate.getId());
    }

    @Override
    public void removeElement(String id) {
        JQuickBICanvasElement element = requireElement(id);
        checkEditable(element);
        String parentId = element.getParentId();
        for (JQuickBICanvasElement child : new ArrayList<JQuickBICanvasElement>(elements.values())) {
            if (id.equals(child.getParentId())) {
                child.setParentId(parentId);
            }
        }
        elements.remove(id);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_REMOVED, id);
    }

    @Override
    public void updateElement(JQuickCanvasElement element) {
        if (!(element instanceof JQuickBICanvasElement)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "仅支持数据模块的元素实现");
        }
        JQuickBICanvasElement candidate = (JQuickBICanvasElement) element;
        if (!elements.containsKey(candidate.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND,
                    "画布元素不存在: " + candidate.getId());
        }
        checkEditable(requireElement(candidate.getId()));
        validateParent(candidate);
        elements.put(candidate.getId(), candidate);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, candidate.getId());
    }

    /**
     * 批量新增元素。所有元素通过校验后再写入，任一项失败则全部不生效。
     */
    public void addElements(Collection<JQuickCanvasElement> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "批量新增元素清单不能为空");
        }
        Map<String, JQuickBICanvasElement> staged = new LinkedHashMap<String, JQuickBICanvasElement>();
        for (JQuickCanvasElement candidate : candidates) {
            JQuickBICanvasElement element = requireDataElement(candidate);
            if (elements.containsKey(element.getId()) || staged.containsKey(element.getId())) {
                throw JQuickBIException.of(JQuickErrorCode.CANVAS_ELEMENT_DUPLICATE,
                        "画布元素标识重复: " + element.getId());
            }
            staged.put(element.getId(), element);
        }
        elements.putAll(staged);
        try {
            for (JQuickBICanvasElement element : staged.values()) {
                validateParent(element);
            }
        } catch (RuntimeException error) {
            for (String id : staged.keySet()) {
                elements.remove(id);
            }
            throw error;
        }
        incrementVersion();
        for (String id : staged.keySet()) {
            record(JQuickBIDomainEventType.ELEMENT_ADDED, id);
        }
    }

    /**
     * 批量删除元素，并把其直接子元素的父引用提升到被删除元素的父级。
     */
    public void removeElements(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "批量删除元素标识不能为空");
        }
        List<JQuickBICanvasElement> removed = new ArrayList<JQuickBICanvasElement>();
        for (String id : ids) {
            JQuickBICanvasElement element = requireElement(id);
            checkEditable(element);
            removed.add(element);
        }
        for (JQuickBICanvasElement element : removed) {
            String parentId = element.getParentId();
            for (JQuickBICanvasElement child : new ArrayList<JQuickBICanvasElement>(elements.values())) {
                if (element.getId().equals(child.getParentId())) {
                    child.setParentId(parentId);
                }
            }
            elements.remove(element.getId());
            record(JQuickBIDomainEventType.ELEMENT_REMOVED, element.getId());
        }
        incrementVersion();
    }

    /**
     * 批量更新元素。所有元素通过校验后再替换，任一项失败则全部不生效。
     */
    public void updateElements(Collection<JQuickCanvasElement> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "批量更新元素清单不能为空");
        }
        Map<String, JQuickBICanvasElement> staged = new LinkedHashMap<String, JQuickBICanvasElement>();
        for (JQuickCanvasElement candidate : candidates) {
            JQuickBICanvasElement element = requireDataElement(candidate);
            JQuickBICanvasElement current = elements.get(element.getId());
            if (current == null) {
                throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND,
                        "画布元素不存在: " + element.getId());
            }
            checkEditable(current);
            validateParent(element);
            staged.put(element.getId(), element);
        }
        elements.putAll(staged);
        incrementVersion();
        for (String id : staged.keySet()) {
            record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, id);
        }
    }

    @Override
    public void incrementVersion() {
        this.version++;
        this.updatedAt = System.currentTimeMillis();
    }

    /**
     * 校验编辑请求携带的版本号与当前版本一致。
     *
     * @param expectedVersion 请求方预期的版本号
     */
    public void checkVersion(long expectedVersion) {
        if (expectedVersion != version) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_VERSION_CONFLICT,
                    "画布版本冲突: expected=" + expectedVersion + ", current=" + version);
        }
    }

    /**
     * 移动元素。
     *
     * @param id 元素标识
     * @param x  横坐标
     * @param y  纵坐标
     */
    public void moveElement(String id, int x, int y) {
        JQuickBICanvasElement element = requireElement(id);
        checkEditable(element);
        element.setX(x);
        element.setY(y);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_MOVED, id);
    }

    /**
     * 调整元素尺寸。
     *
     * @param id     元素标识
     * @param width  宽度，需大于 0
     * @param height 高度，需大于 0
     */
    public void resizeElement(String id, int width, int height) {
        JQuickBICanvasElement element = requireElement(id);
        checkEditable(element);
        element.setWidth(width);
        element.setHeight(height);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_RESIZED, id);
    }

    public void setElementVisible(String id, boolean visible) {
        JQuickBICanvasElement element = requireElement(id);
        element.setVisible(visible);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, id);
    }

    public void setElementLocked(String id, boolean locked) {
        JQuickBICanvasElement element = requireElement(id);
        element.setLocked(locked);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, id);
    }

    public void setElementzIndex(String id, int zIndex) {
        JQuickBICanvasElement element = requireElement(id);
        checkEditable(element);
        element.setzIndex(zIndex);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, id);
    }

    public void setElementParent(String id, String parentId) {
        JQuickBICanvasElement element = requireElement(id);
        checkEditable(element);
        element.setParentId(parentId);
        validateParent(element);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, id);
    }

    public void setElementBinding(String id, JQuickBIBinding binding) {
        JQuickBICanvasElement element = requireElement(id);
        checkEditable(element);
        element.setBinding(binding);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, id);
    }

    /**
     * 复制元素。
     *
     * @param sourceId 源元素标识
     * @param newId    新元素标识
     * @return 新元素
     */
    public JQuickBICanvasElement duplicateElement(String sourceId, String newId) {
        JQuickBICanvasElement source = requireElement(sourceId);
        checkEditable(source);
        if (newId == null || newId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "新元素标识不能为空");
        }
        JQuickBICanvasElement copy = source.copy(newId);
        copy.setX(source.getX() + 10);
        copy.setY(source.getY() + 10);
        addElement(copy);
        return copy;
    }

    /**
     * 把全部元素放入容器，形成分组。
     *
     * @param ids     待分组元素标识
     * @param groupId 新容器标识
     * @return 新容器
     */
    public JQuickBICanvasElement group(List<String> ids, String groupId) {
        if (ids == null || ids.isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "分组元素清单不能为空");
        }
        List<JQuickBICanvasElement> children = new ArrayList<JQuickBICanvasElement>();
        String parentId = null;
        boolean first = true;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        int bottom = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE;
        for (String id : ids) {
            JQuickBICanvasElement child = requireElement(id);
            checkEditable(child);
            if (first) {
                parentId = child.getParentId();
                first = false;
            } else if (!equal(parentId, child.getParentId())) {
                throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "仅支持同一父元素下的分组");
            }
            children.add(child);
            minX = Math.min(minX, child.getX());
            minY = Math.min(minY, child.getY());
            right = Math.max(right, child.getX() + child.getWidth());
            bottom = Math.max(bottom, child.getY() + child.getHeight());
            minZ = Math.min(minZ, child.getzIndex());
        }
        JQuickBICanvasElement group = new JQuickBICanvasElement(
                groupId, JQuickElementType.CONTAINER, minX, minY,
                right - minX, bottom - minY, minZ - 1);
        group.setParentId(parentId);
        addElement(group);
        for (JQuickBICanvasElement child : children) {
            child.setParentId(groupId);
            incrementVersion();
        }
        record(JQuickBIDomainEventType.ELEMENT_GROUPED, groupId);
        return group;
    }

    /**
     * 解除容器分组，保留子元素。
     *
     * @param groupId 容器标识
     */
    public void ungroup(String groupId) {
        JQuickBICanvasElement group = requireElement(groupId);
        checkEditable(group);
        if (group.getElementType() != JQuickElementType.CONTAINER) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID, "解组目标必须为容器元素");
        }
        for (JQuickBICanvasElement child : new ArrayList<JQuickBICanvasElement>(elements.values())) {
            if (groupId.equals(child.getParentId())) {
                child.setParentId(group.getParentId());
            }
        }
        elements.remove(groupId);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_UNGROUPED, groupId);
    }

    public List<JQuickCanvasElement> childrenOf(String parentId) {
        List<JQuickCanvasElement> children = new ArrayList<JQuickCanvasElement>();
        for (JQuickBICanvasElement element : elements.values()) {
            if (equal(parentId, element.getParentId())) {
                children.add(element);
            }
        }
        return Collections.unmodifiableList(children);
    }

    public void addInteractionRule(JQuickBIInteractionRule rule) {
        interactionConfig.addRule(rule);
        incrementVersion();
        record(JQuickBIDomainEventType.ELEMENT_PROPERTY_CHANGED, rule.getTargetId());
    }

    /**
     * 计算元素相对画布左上角的绝对占位矩形。
     *
     * @param id 元素标识
     * @return 绝对占位矩形
     */
    public JQuickRect absoluteRect(String id) {
        JQuickBICanvasElement element = requireElement(id);
        int x = element.getX();
        int y = element.getY();
        Set<String> visited = new HashSet<String>();
        visited.add(id);
        String parentId = element.getParentId();
        while (parentId != null) {
            if (!visited.add(parentId)) {
                throw JQuickBIException.of(JQuickErrorCode.CANVAS_NESTING_CYCLE,
                        "画布元素嵌套成环: " + parentId);
            }
            JQuickBICanvasElement parent = requireElement(parentId);
            x += parent.getX();
            y += parent.getY();
            parentId = parent.getParentId();
        }
        return new JQuickRect(x, y, element.getWidth(), element.getHeight());
    }

    /**
     * 发布当前版本。
     *
     * @param at 发布时间，Epoch 毫秒
     */
    public void publish(long at) {
        if (at <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "发布时间必须为正数: " + at);
        }
        setPublishStatus(JQuickPublishStatus.PUBLISHED);
        this.publishedAt = at;
        incrementVersion();
        versions.add(snapshot());
        record(JQuickBIDomainEventType.CANVAS_PUBLISHED, null);
    }

    /**
     * 归档当前画布。
     */
    public void archive() {
        setPublishStatus(JQuickPublishStatus.ARCHIVED);
        incrementVersion();
        record(JQuickBIDomainEventType.CANVAS_ARCHIVED, null);
    }

    /**
     * 回滚到指定发布版本。
     *
     * @param targetVersion 目标版本号
     */
    public void rollbackTo(long targetVersion) {
        JQuickBICanvasVersion snapshot = null;
        for (JQuickBICanvasVersion candidate : versions) {
            if (candidate.getVersion() == targetVersion) {
                snapshot = candidate;
                break;
            }
        }
        if (snapshot == null) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND,
                    "发布版本不存在: " + targetVersion);
        }
        List<JQuickBICanvasVersion> history = new ArrayList<JQuickBICanvasVersion>(versions);
        applySnapshot(snapshot);
        this.versions.clear();
        this.versions.addAll(history);
        incrementVersion();
        record(JQuickBIDomainEventType.CANVAS_ROLLED_BACK, null);
    }

    /**
     * 返回并清空待发布领域事件。
     *
     * @return 领域事件清单
     */
    public List<JQuickDomainEvent> drainEvents() {
        List<JQuickDomainEvent> drained = new ArrayList<JQuickDomainEvent>(pendingEvents);
        pendingEvents.clear();
        return drained;
    }

    /**
     * 生成持久化文档。
     *
     * @return 画布文档
     */
    public JQuickBICanvasDocument toDocument() {
        JQuickBICanvasDocument document = new JQuickBICanvasDocument();
        document.setId(id);
        document.setName(name);
        document.setWidth(width);
        document.setHeight(height);
        document.setBackground(background);
        document.setThemeRef(themeRef);
        document.setVersion(version);
        document.setPublishStatus(publishStatus);
        document.setPublishedAt(publishedAt);
        document.setAuthor(author);
        document.setCreatedAt(createdAt);
        document.setUpdatedAt(updatedAt);
        document.setLayoutType(layoutType);
        document.setMetadata(metadata);
        List<JQuickBIElementDocument> elementDocuments = new ArrayList<JQuickBIElementDocument>();
        for (JQuickBICanvasElement element : elements.values()) {
            elementDocuments.add(JQuickBIElementDocument.fromElement(element));
        }
        document.setElements(elementDocuments);
        List<JQuickBIInteractionRuleDocument> ruleDocuments = new ArrayList<JQuickBIInteractionRuleDocument>();
        for (JQuickBIInteractionRule rule : interactionConfig.getRules()) {
            ruleDocuments.add(JQuickBIInteractionRuleDocument.fromRule(rule));
        }
        document.setInteractions(ruleDocuments);
        document.setVersions(new ArrayList<JQuickBICanvasVersion>(versions));
        return document;
    }

    private JQuickBICanvasElement requireElement(String id) {
        JQuickBICanvasElement element = elements.get(id);
        if (element == null) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NOT_FOUND, "画布元素不存在: " + id);
        }
        return element;
    }

    private void checkEditable(JQuickBICanvasElement element) {
        if (element.isLocked()) {
            throw JQuickBIException.of(JQuickErrorCode.EDIT_COMMAND_INVALID,
                    "元素已锁定: " + element.getId());
        }
    }

    private void validateParent(JQuickBICanvasElement element) {
        String parentId = element.getParentId();
        if (parentId == null) {
            return;
        }
        if (parentId.equals(element.getId()) || !elements.containsKey(parentId)) {
            throw JQuickBIException.of(JQuickErrorCode.CANVAS_NESTING_CYCLE,
                    "父元素不存在或指向自身: " + parentId);
        }
        Set<String> visited = new HashSet<String>();
        visited.add(element.getId());
        String current = parentId;
        while (current != null) {
            if (!visited.add(current)) {
                throw JQuickBIException.of(JQuickErrorCode.CANVAS_NESTING_CYCLE,
                        "画布元素嵌套成环: " + current);
            }
            JQuickBICanvasElement parent = elements.get(current);
            if (parent == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "父元素不存在: " + current);
            }
            current = parent.getParentId();
        }
    }

    private JQuickBICanvasVersion snapshot() {
        JQuickBICanvasVersion snapshot = new JQuickBICanvasVersion();
        snapshot.setVersion(version);
        snapshot.setPublishedAt(publishedAt);
        snapshot.setName(name);
        snapshot.setWidth(width);
        snapshot.setHeight(height);
        snapshot.setBackground(background);
        snapshot.setThemeRef(themeRef);
        snapshot.setPublishStatus(publishStatus);
        snapshot.setAuthor(author);
        snapshot.setCreatedAt(createdAt);
        snapshot.setUpdatedAt(updatedAt);
        snapshot.setLayoutType(layoutType);
        snapshot.setMetadata(metadata);
        List<JQuickBIElementDocument> elementDocuments = new ArrayList<JQuickBIElementDocument>();
        for (JQuickBICanvasElement element : elements.values()) {
            elementDocuments.add(JQuickBIElementDocument.fromElement(element));
        }
        snapshot.setElements(elementDocuments);
        List<JQuickBIInteractionRuleDocument> ruleDocuments = new ArrayList<JQuickBIInteractionRuleDocument>();
        for (JQuickBIInteractionRule rule : interactionConfig.getRules()) {
            ruleDocuments.add(JQuickBIInteractionRuleDocument.fromRule(rule));
        }
        snapshot.setInteractions(ruleDocuments);
        return snapshot;
    }

    private void applySnapshot(JQuickBICanvasVersion snapshot) {
        setName(snapshot.getName());
        setWidth(snapshot.getWidth());
        setHeight(snapshot.getHeight());
        this.background = snapshot.getBackground();
        this.themeRef = snapshot.getThemeRef();
        setVersion(snapshot.getVersion());
        setPublishStatus(snapshot.getPublishStatus());
        this.publishedAt = snapshot.getPublishedAt();
        setAuthor(snapshot.getAuthor());
        setCreatedAt(snapshot.getCreatedAt());
        setUpdatedAt(snapshot.getUpdatedAt());
        setLayoutType(snapshot.getLayoutType());
        setMetadata(snapshot.getMetadata());
        elements.clear();
        for (JQuickBIElementDocument elementDocument : snapshot.getElements()) {
            JQuickBICanvasElement element = elementDocument.toElement();
            elements.put(element.getId(), element);
        }
        interactionConfig.clear();
        for (JQuickBIInteractionRuleDocument ruleDocument : snapshot.getInteractions()) {
            interactionConfig.addRule(ruleDocument.toRule());
        }
    }

    private void record(JQuickBIDomainEventType type, String elementId) {
        JQuickDomainEvent event = new JQuickDomainEvent();
        event.setId(UUID.randomUUID().toString());
        event.setEventType(type.getValue());
        event.setSource(id);
        event.setTimestamp(System.currentTimeMillis());
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("canvasId", id);
        payload.put("version", version);
        if (elementId != null) {
            payload.put("elementId", elementId);
        }
        event.setPayload(payload);
        pendingEvents.add(event);
    }
}
