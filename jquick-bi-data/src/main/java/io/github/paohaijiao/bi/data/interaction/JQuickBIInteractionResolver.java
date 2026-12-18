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

import java.util.*;

/**
 * 联动依赖解析与环检测。配置只产出交互协议，不执行浏览器事件。
 */
public final class JQuickBIInteractionResolver {

    private JQuickBIInteractionResolver() {
    }

    /**
     * 校验联动依赖图中不存在环。
     *
     * @param config 联动配置
     * @throws JQuickBIException 配置为空或存在环
     */
    public static void validate(JQuickBIInteractionConfig config) {
        if (config == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "联动配置不能为 null");
        }
        Map<String, List<String>> graph = graph(config);
        Set<String> visited = new HashSet<String>();
        Set<String> visiting = new HashSet<String>();
        for (String node : graph.keySet()) {
            visit(node, graph, visited, visiting);
        }
    }

    /**
     * 返回从指定元素出发可触达的目标元素。
     *
     * @param config   联动配置
     * @param sourceId 来源元素标识
     * @return 目标元素标识清单，按触达顺序排列
     */
    public static List<String> resolveTargets(JQuickBIInteractionConfig config, String sourceId) {
        validate(config);
        if (sourceId == null || sourceId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "来源元素标识不能为空");
        }
        Map<String, List<String>> graph = graph(config);
        Set<String> result = new LinkedHashSet<String>();
        Deque<String> queue = new ArrayDeque<String>();
        Set<String> seen = new HashSet<String>();
        queue.add(sourceId);
        seen.add(sourceId);
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            List<String> targets = graph.get(current);
            if (targets == null) {
                continue;
            }
            for (String target : targets) {
                if (seen.add(target)) {
                    result.add(target);
                    queue.addLast(target);
                }
            }
        }
        return new ArrayList<String>(result);
    }

    /**
     * 把来源元素的直接联动规则转换为交互协议清单。
     *
     * @param config       联动配置
     * @param canvas       所属画布
     * @param sourceId     来源元素标识
     * @param sourceParams 来源参数
     * @return 交互协议清单
     */
    public static List<JQuickInteraction> toInteractions(JQuickBIInteractionConfig config, JQuickCanvas canvas, String sourceId, Map<String, Object> sourceParams) {
        validate(config);
        if (sourceId == null || sourceId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "来源元素标识不能为空");
        }
        List<JQuickInteraction> interactions = new ArrayList<JQuickInteraction>();
        for (JQuickBIInteractionRule rule : config.getRules()) {
            if (rule.isEnabled() && sourceId.equals(rule.getSourceId())) {
                interactions.add(rule.toInteraction(canvas, sourceParams));
            }
        }
        return interactions;
    }

    private static Map<String, List<String>> graph(JQuickBIInteractionConfig config) {
        Map<String, List<String>> graph = new HashMap<String, List<String>>();
        for (JQuickBIInteractionRule rule : config.getRules()) {
            if (!rule.isEnabled()) {
                continue;
            }
            List<String> targets = graph.get(rule.getSourceId());
            if (targets == null) {
                targets = new ArrayList<String>();
                graph.put(rule.getSourceId(), targets);
            }
            targets.add(rule.getTargetId());
        }
        return graph;
    }

    private static void visit(String node, Map<String, List<String>> graph, Set<String> visited, Set<String> visiting) {
        if (visiting.contains(node)) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "联动规则形成环: " + node);
        }
        if (!visited.add(node)) {
            return;
        }
        visiting.add(node);
        List<String> targets = graph.get(node);
        if (targets != null) {
            for (String target : targets) {
                visit(target, graph, visited, visiting);
            }
        }
        visiting.remove(node);
    }
}
