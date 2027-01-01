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
package io.github.paohaijiao.bi.data;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.data.binding.JQuickBIBindingValidator;
import io.github.paohaijiao.bi.data.canvas.JQuickBIBinding;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.expr.JQuickBIExpression;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionConfig;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionResolver;
import io.github.paohaijiao.bi.data.interaction.JQuickBIInteractionRule;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 数据绑定校验与联动配置测试。
 */
class JQuickBIBindingAndInteractionTest {

    @Test
    void bindingValidatorChecksExpressionReferences() {
        JQuickBIBinding binding = new JQuickBIBinding("dataset-1", "amount", null, new JQuickBIExpression("${amount} + ${region}"), null);
        JQuickBIBindingValidator.validate(binding, Collections.singletonList("amount"), Collections.singletonList("region"));
        assertEquals(JQuickErrorCode.SEMANTIC_FIELD_MISSING, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(binding, Collections.singletonList("amount"), Collections.<String>emptyList())).getErrorCode());
    }

    @Test
    void bindingRequiresAtLeastOneReference() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class, () -> JQuickBIBindingValidator.validate(new JQuickBIBinding(), null, null)).getErrorCode());
    }

    @Test
    void interactionResolverDetectsCycle() {
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        config.addRule(new JQuickBIInteractionRule("r1", "a", "b", JQuickInteractionType.FILTER));
        config.addRule(new JQuickBIInteractionRule("r2", "b", "a", JQuickInteractionType.DRILL));
        assertEquals(JQuickErrorCode.INTERACTION_REJECTED, assertThrows(JQuickBIException.class, () -> JQuickBIInteractionResolver.validate(config)).getErrorCode());
    }

    @Test
    void interactionResolverResolvesTransitiveTargets() {
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        config.addRule(new JQuickBIInteractionRule("r1", "a", "b", JQuickInteractionType.FILTER));
        config.addRule(new JQuickBIInteractionRule("r2", "b", "c", JQuickInteractionType.FILTER));
        assertEquals(Arrays.asList("b", "c"), JQuickBIInteractionResolver.resolveTargets(config, "a"));
    }

    @Test
    void interactionRuleProducesCoreProtocol() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        JQuickBIInteractionRule rule = new JQuickBIInteractionRule("r1", "filter-1", "chart-1", JQuickInteractionType.FILTER);
        rule.setParamName("region");
        rule.setTargetParam("area");
        config.addRule(rule);
        Map<String, Object> params = Collections.<String, Object>singletonMap("region", "east");
        List<JQuickInteraction> interactions = JQuickBIInteractionResolver.toInteractions(config, canvas, "filter-1", params);
        assertEquals(1, interactions.size());
        assertEquals(JQuickInteractionType.FILTER, interactions.get(0).getType());
        assertEquals("chart-1", interactions.get(0).getTargetId());
        assertEquals("canvas-1", interactions.get(0).getSourceCanvasId());
        assertEquals("east", interactions.get(0).getParams().get("area"));
    }
}
