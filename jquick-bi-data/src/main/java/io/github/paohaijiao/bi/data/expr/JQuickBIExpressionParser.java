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
package io.github.paohaijiao.bi.data.expr;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import io.github.paohaijiao.bi.core.expr.JQuickExpressionParser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 自研表达式解析器。校验表达式源文本并生成表达式对象，解析与求值由表达式引擎完成。
 */
@Priority(100)
public class JQuickBIExpressionParser implements JQuickExpressionParser {

    private static final Pattern REFERENCE = Pattern.compile("\\$\\{([^{}]*)\\}");

    private static final String OPERATOR_TAIL = "+-*/%&&||==!=><";

    @Override
    public boolean supports(String source) {
        return source != null && !source.trim().isEmpty();
    }

    @Override
    public JQuickExpression parse(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        }
        validate(source);
        return new JQuickBIExpression(source);
    }

    private void validate(String source) {
        Matcher matcher = REFERENCE.matcher(source);
        while (matcher.find()) {
            String reference = matcher.group(1);
            if (!reference.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
                throw error("变量引用名称非法: " + reference);
            }
        }
        int parentheses = 0;
        char quote = '\0';
        for (int index = 0; index < source.length(); index++) {
            char ch = source.charAt(index);
            if (quote != '\0') {
                if (ch == '\\') {
                    index++;
                } else if (ch == quote) {
                    quote = '\0';
                }
                continue;
            }
            if (ch == '"' || ch == '\'') {
                quote = ch;
            } else if (ch == '(') {
                parentheses++;
            } else if (ch == ')') {
                parentheses--;
                if (parentheses < 0) {
                    throw error("表达式括号不匹配");
                }
            }
        }
        if (quote != '\0') {
            throw error("字符串字面量缺少结束引号");
        }
        if (parentheses != 0) {
            throw error("表达式括号不匹配");
        }
        String text = source.trim();
        while (text.endsWith(";")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        if (text.isEmpty() || OPERATOR_TAIL.indexOf(text.charAt(text.length() - 1)) >= 0) {
            throw error("表达式语法不完整");
        }
    }

    private JQuickBIException error(String message) {
        return JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, message);
    }
}
