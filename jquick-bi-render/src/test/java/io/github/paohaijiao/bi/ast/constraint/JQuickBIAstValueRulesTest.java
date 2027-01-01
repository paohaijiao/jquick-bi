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

package io.github.paohaijiao.bi.ast.constraint;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JQuickBIAstValueRulesTest {

    @Test
    void enumerationAndScalarRulesFollowWorkbookValues() {
        assertTrue(JQuickBIAstValueRules.BOOLEAN.matches("yes"));
        assertTrue(JQuickBIAstValueRules.BOOLEAN.matches("FALSE"));
        assertFalse(JQuickBIAstValueRules.BOOLEAN.matches("maybe"));
        assertTrue(JQuickBIAstValueRules.BORDER_STYLE.matches("Dashed"));
        assertFalse(JQuickBIAstValueRules.BORDER_STYLE.matches("wave"));
        assertTrue(JQuickBIAstValueRules.POSITIVE_INTEGER.matches(3));
        assertFalse(JQuickBIAstValueRules.POSITIVE_INTEGER.matches(0));
        assertTrue(JQuickBIAstValueRules.TEXT_ALIGN.matches("center"));
        assertFalse(JQuickBIAstValueRules.TEXT_ALIGN.matches("middle"));
        assertTrue(JQuickBIAstValueRules.FONT.matches("helvetica_bold"));
        assertFalse(JQuickBIAstValueRules.FONT.matches("Arial"));
        assertTrue(JQuickBIAstValueRules.FONT_SCRIPT.matches("RIGHT_TO_LEFT_ARABIC"));
        assertFalse(JQuickBIAstValueRules.FONT_SCRIPT.matches("unknown"));
    }

    @Test
    void lengthAndColorRulesAcceptDocumentedForms() {
        assertTrue(JQuickBIAstValueRules.LENGTH.matches("auto"));
        assertTrue(JQuickBIAstValueRules.LENGTH.matches("-1"));
        assertTrue(JQuickBIAstValueRules.LENGTH.matches("12.5%"));
        assertFalse(JQuickBIAstValueRules.LENGTH.matches("12em"));
        assertTrue(JQuickBIAstValueRules.MULTI_LENGTH.matches("1px 2 3% auto"));
        assertFalse(JQuickBIAstValueRules.MULTI_LENGTH.matches("1px 2px 3px 4px 5px"));

        assertTrue(JQuickBIAstValueRules.COLOR.matches("#fff"));
        assertTrue(JQuickBIAstValueRules.COLOR.matches("#aabbcc"));
        assertTrue(JQuickBIAstValueRules.COLOR.matches("rgb(1, 2, 3)"));
        assertTrue(JQuickBIAstValueRules.COLOR.matches("linear-gradient(red, blue)"));
        assertFalse(JQuickBIAstValueRules.COLOR.matches("not-a-color"));
        assertFalse(JQuickBIAstValueRules.COLOR.matches(null));
    }

    @Test
    void numericRangeRulesEnforceBounds() {
        JQuickBIAstValueRule ratio = JQuickBIAstValueRules.doubleRange("比例", 0.0, 1.0);
        JQuickBIAstValueRule count = JQuickBIAstValueRules.intRange("数量", 1, 10);
        assertTrue(ratio.matches("0.5"));
        assertTrue(ratio.matches(1));
        assertFalse(ratio.matches("1.2"));
        assertFalse(ratio.matches("abc"));
        assertTrue(count.matches(10));
        assertFalse(count.matches(11));
        assertFalse(count.matches(null));
        assertTrue(JQuickBIAstValueRules.NUMBER.matches("-1.5"));
    }
}
