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
package io.github.paohaijiao.bi.data.document;

import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import lombok.Data;

/**
 * 联动规则的持久化表示。
 */
@Data
public class JQuickBIInteractionRuleDocument {

    private String id;

    private String sourceId;

    private String targetId;

    private JQuickInteractionType type;

    private String event;

    private String paramName;

    private String targetParam;

    private boolean enabled;

    public JQuickBIInteractionRuleDocument() {
    }

    public static JQuickBIInteractionRuleDocument fromRule(JQuickBIInteractionRule rule) {
        JQuickBIInteractionRuleDocument document = new JQuickBIInteractionRuleDocument();
        document.id = rule.getId();
        document.sourceId = rule.getSourceId();
        document.targetId = rule.getTargetId();
        document.type = rule.getType();
        document.event = rule.getEvent();
        document.paramName = rule.getParamName();
        document.targetParam = rule.getTargetParam();
        document.enabled = rule.isEnabled();
        return document;
    }

    public JQuickBIInteractionRule toRule() {
        JQuickBIInteractionRule rule = new JQuickBIInteractionRule();
        rule.setId(id);
        rule.setSourceId(sourceId);
        rule.setTargetId(targetId);
        rule.setType(type);
        rule.setEvent(event);
        rule.setParamName(paramName);
        rule.setTargetParam(targetParam);
        rule.setEnabled(enabled);
        return rule;
    }

}
