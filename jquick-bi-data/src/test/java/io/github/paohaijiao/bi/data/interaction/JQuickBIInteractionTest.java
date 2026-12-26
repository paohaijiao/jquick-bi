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
import io.github.paohaijiao.bi.core.interact.JQuickInteraction;
import io.github.paohaijiao.bi.core.interact.JQuickInteractionType;
import io.github.paohaijiao.bi.data.JQuickBITestSupport;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
