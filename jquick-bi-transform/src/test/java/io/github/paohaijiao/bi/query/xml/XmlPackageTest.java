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

package io.github.paohaijiao.bi.query.xml;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** io/github/paohaijiao/bi/query/xml 包级业务测试。 */
class XmlPackageTest {

    /**
     * 校验注册器以更高版本替换定义。
     */
    @Test
    void registryReplacesDefinitionsWithNewerVersions() {
        JQuickBIQueryXmlRegistry registry = new JQuickBIQueryXmlRegistry();
        assertEquals(1, registry.reload(stream(1)));
        assertEquals(1, registry.all().size());
        assertEquals(1, registry.reload(stream(1)));
        assertEquals(1, registry.reload(stream(2)));
        JQuickBIQueryDefinition definition = registry.get("daily-sales");
        assertNotNull(definition);
        assertEquals(2L, definition.getVersion());
        registry.remove("daily-sales");
        assertEquals(0, registry.all().size());
    }

    private static ByteArrayInputStream stream(long version) {
        String xml = "<queries><query id=\"daily-sales\" dataSourceId=\"ds-1\" version=\""
                + version + "\">"
                + "<sql><![CDATA[SELECT field(region) -> region:string FROM MYSQL()]]></sql>"
                + "<variable name=\"tenantId\"/></query></queries>";
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }
}
