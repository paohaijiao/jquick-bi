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
package io.github.paohaijiao.bi.core.util;

import com.github.paohaijiao.model.JSONArray;
import com.github.paohaijiao.model.JSONObject;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.render.JQuickStyleDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 异常、JSON、分页、时间与校验等通用能力的测试。
 */
class JQuickFoundationTest {

    @Test
    void exceptionCarriesCategoryCodeAndLocatableDetail() {
        JQuickBIException exception = JQuickBIException.of(JQuickErrorCode.STORAGE_VERSION_CONFLICT, "画布-1");
        assertEquals("BI-STORE-002", exception.getCode());
        assertTrue(exception.getMessage().contains("BI-STORE-002"));
        assertTrue(exception.getMessage().contains("画布-1"));
        assertEquals(JQuickErrorCode.STORAGE_VERSION_CONFLICT, JQuickErrorCode.fromCode("BI-STORE-002"));
    }

    @Test
    void unknownErrorCodeIsRejected() {
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> JQuickErrorCode.fromCode("BI-UNKNOWN")).getErrorCode());
    }

    @Test
    void validationHelpersTranslateFailuresToParameterErrors() {
        JQuickValidate.notBlank("value", "name");
        JQuickValidate.inRange(5, 1, 10, "size");
        JQuickValidate.identifier("element_1", "id");
        assertEquals(JQuickErrorCode.PARAM_REQUIRED,
                assertThrows(JQuickBIException.class, () -> JQuickValidate.notBlank("  ", "name")).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> JQuickValidate.noDuplicates(Arrays.asList("a", "a"), "names")).getErrorCode());
    }

    @Test
    void timeUtilsParseFormatAndTruncateConsistently() {
        long epoch = JQuickTimeUtils.parse("2026-12-13 10:30:45", JQuickTimeUtils.DATETIME_PATTERN);
        assertEquals("2026-12-13 10:30:45", JQuickTimeUtils.format(epoch));
        long dayStart = JQuickTimeUtils.truncate(epoch, "day");
        assertEquals("2026-12-13 00:00:00", JQuickTimeUtils.format(dayStart));
        assertNotNull(JQuickTimeUtils.toDate(epoch));
    }

    @Test
    void pageComputesTotalPagesAndRejectsInvalidValues() {
        JQuickPage<String> page = new JQuickPage<String>(2, 10, 25, Arrays.asList("a", "b"));
        assertEquals(3, page.getTotalPages());
        assertFalse(page.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> page.getRecords().clear());
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class, () -> new JQuickPage<String>(0, 10, 0, Arrays.<String>asList())).getErrorCode());
    }

    @Test
    void styleDeclarationSerializesToStableCssText() {
        Map<String, Object> values = new LinkedHashMap<String, Object>();
        values.put("fontSize", "14px");
        values.put("background", "#fff");
        JQuickStyleDeclaration style = new JQuickStyleDeclaration(values);
        assertEquals("font-size:14px;background:#fff", style.toCssText());
        assertTrue(style.contains("fontSize"));
        style.set("margin", "0");
        assertEquals("3", String.valueOf(style.getProperties().size()));
    }

    @Test
    void jsonUtilsSerializesScalarsAndFormatsObjectTree() {
        assertEquals("\"文本\"", JQuickJsonUtils.toJson("文本"));
        assertEquals("null", JQuickJsonUtils.toJson(null));
        String json = "{\"name\":\"值\",\"items\":[1,2]}";
        String pretty = JQuickJsonUtils.prettyPrint(json, 2);
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("\"name\": \"值\""));
    }

    @Test
    void jsonUtilsKeepsFalseLiteralsWhenReadingJson() {
        JSONObject object = JQuickJsonUtils.fromJson(
                "{\"enabled\":false,\"text\":\"false\"}", JSONObject.class);
        assertEquals(Boolean.FALSE, object.get("enabled"));
        assertEquals("false", object.get("text"));
        JSONArray array = JQuickJsonUtils.fromJson("[true,false]", JSONArray.class);
        assertEquals(Boolean.TRUE, array.get(0));
        assertEquals(Boolean.FALSE, array.get(1));
    }

    @Test
    void jsonObjectRoundTripPreservesNestedMapsAndEnums() {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("tier", JQuickNullPolicy.ERROR.name());
        payload.put("nested", Arrays.asList("a", "b"));
        JQuickStyleDeclaration holder = new JQuickStyleDeclaration();
        holder.setProperties(payload);
        String json = JQuickJsonUtils.toJson(holder);
        JQuickStyleDeclaration restored = JQuickJsonUtils.fromJson(json, JQuickStyleDeclaration.class);
        assertEquals("ERROR", restored.get("tier"));
        assertEquals("b", ((java.util.List<?>) restored.get("nested")).get(1));
    }
}
