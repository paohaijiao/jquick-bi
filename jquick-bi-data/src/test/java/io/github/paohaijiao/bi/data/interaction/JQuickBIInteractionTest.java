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
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIInteractionTest {

    @Test
    void transitiveTargetsAndProtocolParamsAreResolved() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("filter", 0, 0, 100, 40));
        canvas.addElement(JQuickBITestSupport.element("chart", 0, 50, 300, 200));
        canvas.addElement(JQuickBITestSupport.element("table", 310, 50, 300, 200));

        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        JQuickBIInteractionRule first = new JQuickBIInteractionRule("r1", "filter", "chart", JQuickInteractionType.FILTER);
        first.setParamName("region");
        first.setTargetParam("filter.region");
        JQuickBIInteractionRule second = new JQuickBIInteractionRule("r2", "chart", "table", JQuickInteractionType.REFRESH);
        config.addRule(first);
        config.addRule(second);
        JQuickBIInteractionResolver.validate(config);
        List<String> transitive = JQuickBIInteractionResolver.resolveTargets(config, "filter");
        assertEquals(2, transitive.size());
        assertEquals("chart", transitive.get(0));
        assertEquals("table", transitive.get(1));
        List<JQuickInteraction> interactions = JQuickBIInteractionResolver.toInteractions(config, canvas, "filter", Collections.<String, Object>singletonMap("region", "华东"));
        assertEquals(1, interactions.size());
        assertEquals("chart", interactions.get(0).getTargetId());
        assertEquals("华东", interactions.get(0).getParams().get("filter.region"));
    }

    @Test
    void interactionCycleIsRejected() {
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        config.addRule(new JQuickBIInteractionRule("r1", "a", "b", JQuickInteractionType.FILTER));
        config.addRule(new JQuickBIInteractionRule("r2", "b", "a", JQuickInteractionType.FILTER));
        assertThrows(JQuickBIException.class, () -> JQuickBIInteractionResolver.validate(config));
    }

    /**
     * 校验 toInteractions 仅转换来源匹配且启用的直接规则，并填充画布与类型元信息。
     *
     * <pre>
     * 来源 filter 的三条规则中仅 r1、r3 启用，r2 停用、r4 属于其他来源
     * SELECT 'r1' AS rule_id, 'chart' AS target, 'FILTER' AS type  -- filter -> chart
     * UNION ALL
     * SELECT 'r3' AS rule_id, 'kpi' AS target, 'REFRESH' AS type;  -- filter -> kpi
     * </pre>
     */
    @Test
    void toInteractionsConvertsOnlyEnabledDirectRulesForSource() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        JQuickBIInteractionRule first = new JQuickBIInteractionRule("r1", "filter", "chart", JQuickInteractionType.FILTER);
        first.setParamName("region");
        first.setTargetParam("filter.region");
        JQuickBIInteractionRule disabled = new JQuickBIInteractionRule("r2", "filter", "table", JQuickInteractionType.REFRESH);
        disabled.setEnabled(false);
        JQuickBIInteractionRule third = new JQuickBIInteractionRule("r3", "filter", "kpi", JQuickInteractionType.REFRESH);
        JQuickBIInteractionRule other = new JQuickBIInteractionRule("r4", "chart", "table", JQuickInteractionType.FILTER);
        config.addRule(first);
        config.addRule(disabled);
        config.addRule(third);
        config.addRule(other);

        Map<String, Object> params = new HashMap<String, Object>();
        params.put("region", "华东");
        params.put("year", 2026);
        List<JQuickInteraction> interactions = JQuickBIInteractionResolver.toInteractions(config, canvas, "filter", params);

        assertEquals(2, interactions.size());
        JQuickInteraction chartInteraction = interactions.get(0);
        assertTrue(chartInteraction.getId().startsWith("r1:"));
        assertEquals(JQuickInteractionType.FILTER, chartInteraction.getType());
        assertEquals("chart", chartInteraction.getTargetId());
        assertEquals(canvas.getId(), chartInteraction.getSourceCanvasId());
        assertEquals(canvas.getVersion(), chartInteraction.getCanvasVersion());
        assertEquals(1, chartInteraction.getParams().size());
        assertEquals("华东", chartInteraction.getParams().get("filter.region"));

        JQuickInteraction kpiInteraction = interactions.get(1);
        assertTrue(kpiInteraction.getId().startsWith("r3:"));
        assertEquals(JQuickInteractionType.REFRESH, kpiInteraction.getType());
        assertEquals("kpi", kpiInteraction.getTargetId());
        assertTrue(kpiInteraction.getParams().isEmpty());
    }

    /**
     * 校验 targetParam 缺失时以 paramName 作为目标参数键，且源参数缺失或为空时参数表为空。
     *
     * <pre>
     * 未指定目标参数别名时，参数键沿用源字段名 region
     * SELECT region AS param_key, region AS param_value FROM filter_events;
     * </pre>
     */
    @Test
    void toInteractionsFallsBackToParamNameAndHandlesMissingSourceParams() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        JQuickBIInteractionRule rule = new JQuickBIInteractionRule("r1", "filter", "chart", JQuickInteractionType.FILTER);
        rule.setParamName("region");
        config.addRule(rule);

        Map<String, Object> params = Collections.<String, Object>singletonMap("region", "华南");
        JQuickInteraction mapped = JQuickBIInteractionResolver.toInteractions(config, canvas, "filter", params).get(0);
        assertEquals("华南", mapped.getParams().get("region"));

        JQuickInteraction nullParams = JQuickBIInteractionResolver.toInteractions(config, canvas, "filter", null).get(0);
        assertTrue(nullParams.getParams().isEmpty());

        JQuickBIInteractionRule emptyTargetParam = new JQuickBIInteractionRule("r2", "filter", "kpi", JQuickInteractionType.FILTER);
        emptyTargetParam.setParamName("region");
        emptyTargetParam.setTargetParam("");
        config.addRule(emptyTargetParam);
        JQuickInteraction missingKey = JQuickBIInteractionResolver.toInteractions(
                config, canvas, "filter", Collections.<String, Object>singletonMap("year", 2026)).get(1);
        assertTrue(missingKey.getParams().isEmpty());
    }

    /**
     * 校验 toInteractions 拒绝空配置、空来源标识、形成环的配置与空画布，来源无匹配规则时返回空清单。
     *
     * <pre>
     *  无启用规则命中来源时，产出空交互清单
     * SELECT * FROM interactions WHERE source_id = 'none';  -- 0 rows
     * </pre>
     */
    @Test
    void toInteractionsRejectsInvalidArgumentsAndReturnsEmptyWhenNoRuleMatches() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        JQuickBIInteractionConfig config = new JQuickBIInteractionConfig();
        config.addRule(new JQuickBIInteractionRule("r1", "filter", "chart", JQuickInteractionType.FILTER));
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIInteractionResolver.toInteractions(null, canvas, "filter", null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIInteractionResolver.toInteractions(config, canvas, "  ", null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIInteractionResolver.toInteractions(config, null, "filter", null)).getErrorCode());
        assertTrue(JQuickBIInteractionResolver.toInteractions(config, canvas, "unknown", null).isEmpty());

        config.addRule(new JQuickBIInteractionRule("r2", "chart", "filter", JQuickInteractionType.FILTER));
        assertEquals(JQuickErrorCode.INTERACTION_REJECTED,
                assertThrows(JQuickBIException.class,
                        () -> JQuickBIInteractionResolver.toInteractions(config, canvas, "filter", null)).getErrorCode());
        assertFalse(config.getRules().isEmpty());
    }
}
