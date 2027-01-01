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
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.model.JQuickDataType;
import io.github.paohaijiao.bi.query.convert.JQuickBIResultConverter;
import io.github.paohaijiao.bi.query.plan.JQuickBILogicalQuery;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JQuickBIResultConverterTest {

    @Test
    void convertsExternalDataSetForAllRequiredSourceTypes() {
        for (String sourceType : Arrays.asList("MYSQL", "H2", "CSV", "JSON", "REST")) {
            JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
            plan.setConnectorType(sourceType);
            JQuickBIDataSet converted = JQuickBIResultConverter.convert(
                    JQuickBITestSupport.statementDataSet(),
                    plan.getDataSetDefinitionId(),
                    plan.getFields(),
                    Collections.<String>emptySet());

            assertEquals(JQuickDataType.STRING, converted.getColumns().get(0).getDataType());
            assertEquals(JQuickDataType.DECIMAL, converted.getColumns().get(1).getDataType());
            assertEquals(2, converted.getRows().size());
            assertEquals("EAST", converted.getRows().get(0).get("region"));
            assertEquals("WEST", converted.getRows().get(1).get("region"));
            assertEquals("result", converted.firstTable().getName());
        }
    }

    @Test
    void appliesColumnMaskingDuringConversion() {
        JQuickBILogicalQuery plan = JQuickBITestSupport.plan();
        JQuickBIDataSet converted = JQuickBIResultConverter.convert(
                JQuickBITestSupport.statementDataSet(),
                plan.getDataSetDefinitionId(),
                plan.getFields(),
                new HashSet<String>(Arrays.asList("amount")));

        assertEquals("****", converted.getRows().get(0).get("amount"));
        assertEquals("EAST", converted.getRows().get(0).get("region"));
    }

    @Test
    void rejectsNullExternalDataSet() {
        JQuickBIException error = assertThrows(JQuickBIException.class,
                () -> JQuickBIResultConverter.convert(null, "sales",
                        JQuickBITestSupport.plan().getFields(), Collections.<String>emptySet()));

        assertEquals(JQuickErrorCode.QUERY_RESULT_MISMATCH, error.getErrorCode());
    }
}
