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
package io.github.paohaijiao.bi.core.spi;

import io.github.paohaijiao.bi.core.spi.support.JQuickTestSpi;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SPI 注册、优先级与缓存失效测试。
 */
class JQuickSpiRegistryTest {

    @Test
    void loadsAllRegisteredImplementations() {
        List<JQuickTestSpi> services = JQuickSpiRegistry.all(JQuickTestSpi.class);
        assertEquals(3, services.size());
        assertTrue(services.stream().anyMatch(service -> "first".equals(service.getName())));
        assertTrue(services.stream().anyMatch(service -> "second".equals(service.getName())));
        assertTrue(services.stream().anyMatch(service -> "third".equals(service.getName())));
    }

    @Test
    void ordersImplementationsByPriorityAscending() {
        List<String> names = JQuickSpiRegistry.byPriority(JQuickTestSpi.class).stream()
                .map(JQuickTestSpi::getName)
                .collect(Collectors.toList());
        assertEquals(Arrays.asList("first", "second", "third"), names);
    }

    @Test
    void selectsHighestPriorityImplementation() {
        JQuickTestSpi selected = JQuickSpiRegistry.highest(JQuickTestSpi.class).orElseThrow(AssertionError::new);
        assertEquals("first", selected.getName());
    }

    @Test
    void selectsHighestPriorityImplementationMatchingCondition() {
        JQuickTestSpi selected = JQuickSpiRegistry.highest(JQuickTestSpi.class,
                service -> "third".equals(service.getName())).orElseThrow(AssertionError::new);
        assertEquals("third", selected.getName());
    }

    @Test
    void filtersRegisteredImplementationsByCondition() {
        List<JQuickTestSpi> filtered = JQuickSpiRegistry.filtered(JQuickTestSpi.class,
                service -> "second".equals(service.getName()));
        assertEquals(1, filtered.size());
        assertEquals("second", filtered.get(0).getName());
    }

    @Test
    void returnsEveryAvailableImplementation() {
        assertEquals(3, JQuickSpiRegistry.available(JQuickTestSpi.class).size());
    }

    @Test
    void reloadClearsCachedServiceInstances() {
        JQuickTestSpi before = JQuickSpiRegistry.all(JQuickTestSpi.class).get(0);
        JQuickSpiRegistry.reload(JQuickTestSpi.class);
        JQuickTestSpi after = JQuickSpiRegistry.all(JQuickTestSpi.class).get(0);
        assertNotSame(before, after);
        assertEquals(before.getName(), after.getName());
    }
}
