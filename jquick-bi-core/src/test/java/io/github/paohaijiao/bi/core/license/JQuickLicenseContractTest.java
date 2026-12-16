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
package io.github.paohaijiao.bi.core.license;

import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.license.support.JQuickAllowAllLicense;
import io.github.paohaijiao.bi.core.license.support.JQuickHookRecords;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 授权默认策略与钩子回调测试。
 */
class JQuickLicenseContractTest {

    private static final JQuickFeatureKey FREE_KEY = JQuickFeatureKey.of("element.text", JQuickFeatureTier.FREE);

    private static final JQuickFeatureKey PAID_KEY = JQuickFeatureKey.of("element.chart.gauge", JQuickFeatureTier.PAID);

    private final JQuickBIContext context = JQuickBIContext.builder().tenantId("tenant-a").build();

    @AfterEach
    void restoreDefaultRegistration() {
        Thread.currentThread().setContextClassLoader(JQuickLicenseContractTest.class.getClassLoader());
        JQuickSpiRegistry.reload(JQuickLicense.class);
        JQuickHookRecords.clear();
    }

    @Test
    void freesCapabilityWhenNoLicenseImplementationRegistered() {
        assertTrue(JQuickLicenseSupport.isAllowed(FREE_KEY, context));
        assertTrue(JQuickLicenseSupport.isAllowed(JQuickFeatureTier.FREE, context));
    }

    @Test
    void deniesNonFreeCapabilityWhenNoLicenseImplementationRegistered() {
        assertFalse(JQuickLicenseSupport.isAllowed(PAID_KEY, context));
        assertFalse(JQuickLicenseSupport.isAllowed(JQuickFeatureTier.PROFESSIONAL, context));
    }

    @Test
    void deniesNullFeatureKey() {
        assertFalse(JQuickLicenseSupport.isAllowed((JQuickFeatureKey) null, context));
    }

    @Test
    void checkThrowsCategorizedExceptionWhenCapabilityDenied() {
        JQuickBIException exception = assertThrows(JQuickBIException.class,
                () -> JQuickLicenseSupport.check(PAID_KEY, context));
        assertEquals(JQuickErrorCode.LICENSE_DENIED, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("element.chart.gauge"));
    }

    @Test
    void checkPassesWhenCapabilityAllowed() {
        JQuickLicenseSupport.check(FREE_KEY, context);
    }

    @Test
    void registeredLicenseImplementationCanAllowNonFreeCapability() throws Exception {
        Path root = Files.createTempDirectory("jquick-license-registration");
        Path serviceFile = Files.createDirectories(root.resolve("META-INF/services"))
                .resolve(JQuickLicense.class.getName());
        Files.write(serviceFile, Collections.singletonList(JQuickAllowAllLicense.class.getName()), StandardCharsets.UTF_8);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{root.toUri().toURL()}, original)) {
            Thread.currentThread().setContextClassLoader(loader);
            JQuickSpiRegistry.reload(JQuickLicense.class);
            assertTrue(JQuickLicenseSupport.isAllowed(PAID_KEY, context));
        } finally {
            Thread.currentThread().setContextClassLoader(original);
            JQuickSpiRegistry.reload(JQuickLicense.class);
            Files.deleteIfExists(serviceFile);
            Files.deleteIfExists(serviceFile.getParent());
            Files.deleteIfExists(serviceFile.getParent().getParent());
            Files.deleteIfExists(root);
        }
    }

    @Test
    void defaultHookMethodsAllowAndIgnoreBlockedCallback() {
        JQuickLicenseHook hook = new JQuickLicenseHook() { };
        JQuickHtmlNode node = new JQuickHtmlNode() {
            @Override
            public String getNodeName() {
                return "span";
            }

            @Override
            public void render(StringBuilder out) {
                out.append("<span></span>");
            }

            @Override
            public String toString() {
                return "<span></span>";
            }
        };
        assertTrue(hook.beforeCreate(null, context));
        assertTrue(hook.beforeSetAttribute(null, context));
        assertTrue(hook.beforeRender(node, context));
        hook.onBlocked(PAID_KEY, context, "skip");
        assertTrue(JQuickHookRecords.snapshot().isEmpty());
    }

    @Test
    void hooksAreExecutedInPriorityOrderAndRecordOnlyLocatableFields() {
        List<JQuickLicenseHook> hooks = JQuickSpiRegistry.byPriority(JQuickLicenseHook.class);
        assertEquals(2, hooks.size());
        for (JQuickLicenseHook hook : hooks) {
            hook.onBlocked(PAID_KEY, context, "skip");
        }
        assertEquals(Arrays.asList(
                "first:element.chart.gauge:skip",
                "second:element.chart.gauge:skip"), JQuickHookRecords.snapshot());
    }

    @Test
    void featureKeyIdentityDependsOnKeyAndTier() {
        assertEquals(FREE_KEY, JQuickFeatureKey.of("element.text", JQuickFeatureTier.FREE));
        assertFalse(FREE_KEY.equals(JQuickFeatureKey.of("element.text", JQuickFeatureTier.PAID)));
        assertTrue(FREE_KEY.isFree());
        assertFalse(PAID_KEY.isFree());
    }
}
