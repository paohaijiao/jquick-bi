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
package io.github.paohaijiao.bi.ast;

import io.github.paohaijiao.bi.ast.license.JQuickBIAstAttributeIsolation;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstElementIsolation;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstElement;
import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializer;
import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializerConfig;
import io.github.paohaijiao.bi.ast.support.JQuickBIAstTestAuditSink;
import io.github.paohaijiao.bi.ast.support.JQuickBIAstTestHook;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 授权隔离测试。
 */
public class JQuickBIAstLicenseTest {

    private static JQuickBIAstSerializerConfig config(JQuickBIAstElementIsolation element,
                                                      JQuickBIAstAttributeIsolation attribute) {
        return JQuickBIAstSerializerConfig.builder()
                .elementIsolation(element).attributeIsolation(attribute).build();
    }

    private static JQuickBIContext context(boolean allowed) {
        return JQuickBIContext.builder()
                .variables(Collections.singletonMap("license.allowed", Boolean.valueOf(allowed)))
                .build();
    }

    @BeforeEach
    public void reset() {
        JQuickBIAstTestHook.reset();
        JQuickBIAstTestAuditSink.reset();
    }

    @Test
    public void freeElementIsAlwaysAllowed() {
        JQuickBIAstElement div = JQuickBIAstElement.create("div", context(false), null, false);
        div.appendChild(new io.github.paohaijiao.bi.ast.node.JQuickBIAstText("ok"));
        assertEquals("<div>ok</div>", JQuickBIAstSerializer.render(div, context(false),
                JQuickBIAstSerializerConfig.defaultConfig()));
    }

    @Test
    public void deniedPaidElementLeavesNoTraceWithFallback() {
        JQuickBIAstElement checkbox = JQuickBIAstElement.create("checkbox", context(false), null, false);
        checkbox.setAttribute("checked", Boolean.TRUE);
        String html = JQuickBIAstSerializer.render(checkbox, context(false),
                JQuickBIAstSerializerConfig.defaultConfig());
        assertEquals("<p></p>", html);
        assertFalse(html.contains("checkbox"));
        assertFalse(html.contains("checked"));
        assertFalse(html.contains("secret"));
    }

    @Test
    public void licensedPaidElementRendersNormally() {
        JQuickBIAstElement checkbox = JQuickBIAstElement.create("checkbox", context(true), null, false);
        checkbox.setAttribute("checked", Boolean.TRUE);
        String html = JQuickBIAstSerializer.render(checkbox, context(true),
                JQuickBIAstSerializerConfig.defaultConfig());
        assertTrue(html.contains("<checkbox"));
        assertTrue(html.contains("checked"));
    }

    @Test
    public void allElementIsolationStrategiesBehaveAsConfigured() {
        assertEquals("", JQuickBIAstSerializer.render(
                JQuickBIAstElement.create("svg", context(false), config(
                        JQuickBIAstElementIsolation.SKIP,
                        JQuickBIAstAttributeIsolation.DROP), false),
                context(false), config(JQuickBIAstElementIsolation.SKIP,
                        JQuickBIAstAttributeIsolation.DROP)));

        assertEquals("<p></p>", JQuickBIAstSerializer.render(
                JQuickBIAstElement.create("svg", context(false), config(
                        JQuickBIAstElementIsolation.FALLBACK,
                        JQuickBIAstAttributeIsolation.DROP), false),
                context(false), config(JQuickBIAstElementIsolation.FALLBACK,
                        JQuickBIAstAttributeIsolation.DROP)));

        assertEquals("<p>功能不可用</p>", JQuickBIAstSerializer.render(
                JQuickBIAstElement.create("svg", context(false), config(
                        JQuickBIAstElementIsolation.PLACEHOLDER,
                        JQuickBIAstAttributeIsolation.DROP), false),
                context(false), config(JQuickBIAstElementIsolation.PLACEHOLDER,
                        JQuickBIAstAttributeIsolation.DROP)));

        JQuickBIAstSerializerConfig throwing = config(JQuickBIAstElementIsolation.THROW,
                JQuickBIAstAttributeIsolation.DROP);
        assertThrows(JQuickBIException.class,
                () -> JQuickBIAstElement.create("svg", context(false), throwing, false));
    }

    @Test
    public void paidStyleIsDroppedWithoutLicenseAndKeptWithLicense() {
        JQuickBIAstSerializerConfig dropped = config(JQuickBIAstElementIsolation.FALLBACK,
                JQuickBIAstAttributeIsolation.DROP);
        JQuickBIAstElement div = JQuickBIAstElement.create("div", context(false), dropped, false);
        div.setStyle("borderRadius", "4px");
        assertFalse(JQuickBIAstSerializer.render(div, context(false), dropped)
                .contains("border-radius"));

        JQuickBIAstSerializerConfig allowed = config(JQuickBIAstElementIsolation.FALLBACK,
                JQuickBIAstAttributeIsolation.DROP);
        JQuickBIAstElement licensed = JQuickBIAstElement.create("div", context(true), allowed, false);
        licensed.setStyle("borderRadius", "4px");
        assertTrue(JQuickBIAstSerializer.render(licensed, context(true), allowed)
                .contains("border-radius:4px"));
    }

    @Test
    public void beforeRenderHookCanRejectBypass() {
        JQuickBIAstElement div = JQuickBIAstElement.create("div", null, null, false);
        JQuickBIContext rejecting = JQuickBIContext.builder()
                .variables(Collections.singletonMap("hook.reject", Boolean.TRUE)).build();
        assertEquals("", JQuickBIAstSerializer.render(div, rejecting,
                JQuickBIAstSerializerConfig.defaultConfig()));
    }

    @Test
    public void blockedCallsAreAuditedWithoutCredentialLeak() {
        JQuickBIContext context = JQuickBIContext.builder()
                .credential("secret-token").build()
                .withVariable("license.allowed", Boolean.FALSE);
        JQuickBIAstElement.create("checkbox", context, config(
                JQuickBIAstElementIsolation.SKIP,
                JQuickBIAstAttributeIsolation.DROP), false);

        assertFalse(JQuickBIAstTestHook.blocked().isEmpty());
        assertTrue(JQuickBIAstTestHook.blocked().get(0).contains("element.checkbox"));
        assertEquals(1, JQuickBIAstTestAuditSink.records().size());
        JQuickAuditRecord record = JQuickBIAstTestAuditSink.records().get(0);
        assertEquals("AST_LICENSE_BLOCKED", record.getAction());
        assertFalse(record.getDetail().toString().contains("secret-token"));
    }
}
