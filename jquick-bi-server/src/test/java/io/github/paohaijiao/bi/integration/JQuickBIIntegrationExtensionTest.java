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
package io.github.paohaijiao.bi.integration;

import io.github.paohaijiao.bi.ast.serialize.JQuickBIAstSerializer;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickElementDefinition;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlNodeFactory;
import io.github.paohaijiao.bi.core.spi.JQuickSpiRegistry;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorAdapter;
import io.github.paohaijiao.bi.integration.app.JQuickBIIntegrationFixtures;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SPI 扩展、授权隔离与依赖边界验证。
 */
class JQuickBIIntegrationExtensionTest {

    @Test
    void spiExtensionsAreDiscoveredWithoutModuleChanges() {
        List<JQuickElementDefinition> definitions =
                JQuickSpiRegistry.all(JQuickElementDefinition.class);
        assertTrue(definitions.stream().anyMatch(item -> "integration-card".equals(item.getTag())));
        assertTrue(definitions.stream().anyMatch(item -> "integration".equals(
                item.defaultAttributes().get("data-source"))));

        JQuickDataSourceConfig config = new JQuickDataSourceConfig();
        config.setId("custom-source");
        config.setType(io.github.paohaijiao.bi.core.query.JQuickDataSourceType.FILE);
        config.setSubType("JSON");
        JQuickBIConnectorAdapter adapter = JQuickSpiRegistry.highest(
                JQuickBIConnectorAdapter.class, item -> item.supports(config)).orElse(null);
        assertNotNull(adapter);
        assertEquals("integration.test.connector", adapter.getId());

        JQuickSpiRegistry.reload(JQuickBIConnectorAdapter.class);
        assertTrue(JQuickSpiRegistry.all(JQuickBIConnectorAdapter.class).stream()
                .anyMatch(item -> "integration.test.connector".equals(item.getId())));
    }

    @Test
    void nonFreeElementIsIsolatedWithoutLicenseImplementation() {
        JQuickHtmlNodeFactory factory = JQuickSpiRegistry.highest(JQuickHtmlNodeFactory.class)
                .orElseThrow(() -> new AssertionError("未注册 HTML 节点工厂"));
        JQuickHtmlNode svg = factory.createElement("svg");
        String html = JQuickBIAstSerializer.render(svg);
        assertFalse(html.contains("<svg"), html);
    }

    @Test
    void moduleDependenciesRespectLayerBoundaries() throws IOException {
        assertDependencies("jquick-bi-core");
        assertDependencies("jquick-bi-model", "jquick-bi-core");
        assertDependencies("jquick-bi-transform", "jquick-bi-core", "jquick-bi-model");
        assertDependencies("jquick-bi-render", "jquick-bi-core", "jquick-bi-model");
        assertDependencies("jquick-bi-store", "jquick-bi-core");
        assertDependencies("jquick-bi-server", "jquick-bi-core", "jquick-bi-model",
                "jquick-bi-transform", "jquick-bi-render", "jquick-bi-store");
    }

    private static void assertDependencies(String module, String... expected) throws IOException {
        String content = new String(Files.readAllBytes(locatePom(module)), StandardCharsets.UTF_8);
        int start = content.indexOf("<dependencies>");
        int end = content.indexOf("</dependencies>", start);
        assertTrue(start >= 0 && end > start, module + " 缺少 dependencies 段");
        String block = content.substring(start, end);
        Set<String> actual = new LinkedHashSet<String>();
        Matcher matcher = Pattern.compile("<artifactId>(jquick-bi-[a-z]+)</artifactId>").matcher(block);
        while (matcher.find()) {
            actual.add(matcher.group(1));
        }
        assertEquals(new LinkedHashSet<String>(Arrays.asList(expected)), actual,
                module + " 的依赖边界不符合约定");
    }

    private static Path locatePom(String module) {
        Path[] candidates = {
                Paths.get("..", module, "pom.xml"),
                Paths.get(module, "pom.xml"),
                Paths.get("jquick-bi-server", "..", module, "pom.xml")
        };
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        throw new AssertionError("未找到模块 POM: " + module);
    }
}
