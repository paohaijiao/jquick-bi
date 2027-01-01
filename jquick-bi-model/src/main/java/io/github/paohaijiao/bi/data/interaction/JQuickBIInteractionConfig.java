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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.*;

/**
 * 画布元素联动配置集合。
 */
public class JQuickBIInteractionConfig {

    private final Map<String, JQuickBIInteractionRule> rules = new LinkedHashMap<String, JQuickBIInteractionRule>();

    public List<JQuickBIInteractionRule> getRules() {
        return Collections.unmodifiableList(new ArrayList<JQuickBIInteractionRule>(rules.values()));
    }

    public void addRule(JQuickBIInteractionRule rule) {
        if (rule == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "联动规则不能为 null");
        }
        if (rules.containsKey(rule.getId())) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "联动规则标识重复: " + rule.getId());
        }
        rules.put(rule.getId(), rule);
    }

    public void removeRule(String id) {
        rules.remove(id);
    }

    public JQuickBIInteractionRule getRule(String id) {
        return rules.get(id);
    }

    public void clear() {
        rules.clear();
    }
}
