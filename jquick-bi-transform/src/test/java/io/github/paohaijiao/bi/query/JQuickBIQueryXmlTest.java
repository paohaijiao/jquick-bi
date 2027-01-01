/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.query;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.query.xml.JQuickBIQueryDefinition;
import io.github.paohaijiao.bi.query.xml.JQuickBIQueryXmlRegistry;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIQueryXmlTest {

    @Test
    void loadsValidatesAndHotReloadsDefinitions() {
        JQuickBIQueryXmlRegistry registry = new JQuickBIQueryXmlRegistry();
        assertEquals(1, registry.reload(stream(1)));
        JQuickBIQueryDefinition definition = registry.get("daily-sales");
        assertEquals("ds-1", definition.getDataSourceId());
        assertEquals(1L, definition.getVersion());
        assertTrue(definition.getVariables().contains("tenantId"));

        assertEquals(0, registry.reload(stream(0)));
        assertEquals(1L, registry.get("daily-sales").getVersion());

        assertEquals(1, registry.reload(stream(2)));
        assertEquals(2L, registry.get("daily-sales").getVersion());
    }

    @Test
    void rejectsInvalidVariableName() {
        String xml = "<queries><query id=\"q\" dataSourceId=\"ds-1\" version=\"1\">"
                + "<sql>SELECT field(x) -&gt; x:string FROM H2()</sql>"
                + "<variable name=\"bad-name\"/></query></queries>";
        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> new JQuickBIQueryXmlRegistry().reload(
                        new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))));

        assertEquals(JQuickErrorCode.CONFIG_INVALID, error.getErrorCode());
    }

    private static ByteArrayInputStream stream(long version) {
        String xml = "<queries><query id=\"daily-sales\" dataSourceId=\"ds-1\" version=\""
                + version + "\">"
                + "<sql><![CDATA[SELECT field(region) -> region:string FROM MYSQL()]]></sql>"
                + "<variable name=\"tenantId\"/></query></queries>";
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }
}
