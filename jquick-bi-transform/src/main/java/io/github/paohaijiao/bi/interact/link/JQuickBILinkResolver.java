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
package io.github.paohaijiao.bi.interact.link;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 联动目标解析。基于交互参数中的关系图计算直接与传递目标，并在发起前检测环。
 *
 * <p>线程安全：静态解析，不持有可变共享状态。</p>
 */
public final class JQuickBILinkResolver {

    private JQuickBILinkResolver() {
    }

    /**
     * 解析联动目标
     */
    public static JQuickBILinkResolution resolve(JQuickInteraction interaction) {
        if (interaction == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "交互协议不能为 null");
        }
        Map<String, Object> params = interaction.getParams();
        Object sourceValue = params.get("sourceId");
        String source = sourceValue instanceof String && !((String) sourceValue).trim().isEmpty() ? ((String) sourceValue).trim() : interaction.getTargetId();
        Map<String, List<String>> graph = graph(params, source);
        Set<String> visited = new LinkedHashSet<String>();
        Set<String> reachable = new LinkedHashSet<String>();
        Set<String> stack = new LinkedHashSet<String>();
        visited.add(source);
        stack.add(source);
        walk(source, graph, visited, reachable, stack);
        stack.remove(source);
        return new JQuickBILinkResolution(source, new ArrayList<String>(reachable));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, List<String>> graph(Map<String, Object> params, String source) {
        Map<String, List<String>> result = new LinkedHashMap<String, List<String>>();
        Object links = params.get("links");
        if (links instanceof Map<?, ?>) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) links).entrySet()) {
                result.put(String.valueOf(entry.getKey()), asIds(entry.getValue()));
            }
        }
        if (!result.containsKey(source)) {
            List<String> direct = new ArrayList<String>();
            direct.addAll(asIds(params.get("targets")));
            direct.addAll(asIds(params.get("targetId")));
            result.put(source, direct);
        }
        return result;
    }

    private static void walk(String current, Map<String, List<String>> graph, Set<String> visited, Set<String> reachable, Set<String> stack) {
        List<String> nextNodes = graph.get(current);
        if (nextNodes == null || nextNodes.isEmpty()) {
            return;
        }
        for (String next : nextNodes) {
            if (next.equals(current)) {
                throw cycle(path(stack, next));
            }
            if (stack.contains(next)) {
                throw cycle(path(stack, next));
            }
            if (visited.add(next)) {
                reachable.add(next);
                stack.add(next);
                walk(next, graph, visited, reachable, stack);
                stack.remove(next);
            }
        }
    }

    private static List<String> path(Set<String> stack, String next) {
        List<String> result = new ArrayList<String>(stack);
        result.add(next);
        return result;
    }

    private static JQuickBIException cycle(List<String> path) {
        StringBuilder text = new StringBuilder();
        for (String node : path) {
            if (text.length() > 0) {
                text.append(" -> ");
            }
            text.append(node);
        }
        return JQuickBIException.of(JQuickErrorCode.INTERACTION_REJECTED, "联动关系成环: " + text.toString());
    }

    private static List<String> asIds(Object value) {
        List<String> result = new ArrayList<String>();
        if (value == null) {
            return result;
        }
        if (value instanceof String) {
            addId(result, (String) value);
        } else if (value instanceof Collection<?>) {
            for (Object item : (Collection<?>) value) {
                addId(result, item == null ? null : String.valueOf(item));
            }
        } else if (value.getClass().isArray()) {
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                addId(result, String.valueOf(Array.get(value, i)));
            }
        } else {
            addId(result, String.valueOf(value));
        }
        return result;
    }

    private static void addId(List<String> target, String value) {
        if (value != null && !value.trim().isEmpty() && !target.contains(value.trim())) {
            target.add(value.trim());
        }
    }
}
