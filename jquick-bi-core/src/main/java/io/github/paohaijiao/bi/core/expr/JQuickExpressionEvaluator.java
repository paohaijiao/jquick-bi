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
package io.github.paohaijiao.bi.core.expr;

import com.github.paohaijiao.spi.anno.Priority;
import com.github.paohaijiao.xml.JQuickJava;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 自研表达式求值实现。直接接受表达式源文本，解析与求值交由表达式引擎执行。
 *
 * <p>线程安全：实例无状态，每次求值创建独立执行上下文。</p>
 */
@Priority(200)
public class JQuickExpressionEvaluator implements JQuickEvaluator {

    private static final Object NOT_CONDITIONAL = new Object();

    /** 底层脚本引擎持有共享变量状态，求值阶段需要串行化以保证实例线程安全。 */
    private static final Object ENGINE_LOCK = new Object();

    @Override
    public Object evaluate(String source, Map<String, Object> variables, JQuickBIContext context) {
        if (source == null || source.trim().isEmpty()) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        }
        if (variables == null) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式变量表不能为 null");
        }
        Object conditional = evaluateConditional(source, variables, context);
        if (conditional != NOT_CONDITIONAL) {
            return conditional;
        }
        State state = new State(variables);
        String script = translate(source, state);
        Object value;
        try {
            synchronized (ENGINE_LOCK) {
                value = JQuickJava.create().variables(state.engineVariables)
                        .execute("return " + script + ";");
            }
        } catch (JQuickBIException failure) {
            throw failure;
        } catch (RuntimeException failure) {
            JQuickBIException cause = findBiException(failure);
            if (cause != null) {
                throw cause;
            }
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式求值失败: " + failure.getMessage());
        }
        if (value == null && script.contains("__biExpr")) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式求值失败");
        }
        return normalize(value, source);
    }

    private Object evaluateConditional(String source, Map<String, Object> variables, JQuickBIContext context) {
        String text = stripTerminator(source.trim());
        if (!startsWithFunction(text, "IF")) {
            return NOT_CONDITIONAL;
        }
        int close = matchingParenthesis(text, 2);
        if (close != text.length() - 1) {
            return NOT_CONDITIONAL;
        }
        String[] arguments = splitArguments(text.substring(3, close));
        if (arguments.length != 3) {
            throw error(JQuickErrorCode.PARAM_INVALID, "IF 函数需要三个参数");
        }
        boolean selected = truth(evaluate(arguments[0], variables, context));
        return evaluate(arguments[selected ? 1 : 2], variables, context);
    }

    private String translate(String source, State state) {
        StringBuilder out = new StringBuilder();
        int operandStart = 0;
        int position = 0;
        while (position < source.length()) {
            char ch = source.charAt(position);
            if (Character.isWhitespace(ch)) {
                out.append(ch);
                position++;
                continue;
            }
            if (ch == '"' || ch == '\'') {
                int end = scanString(source, position);
                out.append(source, position, end);
                position = end;
                continue;
            }
            if (ch == '$' && position + 1 < source.length() && source.charAt(position + 1) == '{') {
                int end = source.indexOf('}', position + 2);
                if (end < 0) {
                    throw error(JQuickErrorCode.PARAM_INVALID, "变量引用缺少结束符");
                }
                String reference = source.substring(position + 2, end);
                out.append(state.reference(reference));
                position = end + 1;
                continue;
            }
            if (ch == '!' && (position + 1 >= source.length() || source.charAt(position + 1) != '=')) {
                int operand = skipWhitespace(source, position + 1);
                int end = endOfTerm(source, operand);
                out.append(state.function("not")).append('(')
                        .append(translate(source.substring(operand, end), state)).append(')');
                position = end;
                operandStart = out.length();
                continue;
            }
            if (ch == '/') {
                String left = out.substring(operandStart);
                if (left.trim().isEmpty()) {
                    throw error(JQuickErrorCode.PARAM_INVALID, "除法运算符缺少被除数");
                }
                out.setLength(operandStart);
                out.append(state.function("div")).append('(').append(left).append(", ");
                int operand = skipWhitespace(source, position + 1);
                int end = endOfTerm(source, operand);
                out.append(translate(source.substring(operand, end), state)).append(')');
                position = end;
                operandStart = out.length();
                continue;
            }
            String pair = position + 1 < source.length() ? source.substring(position, position + 2) : "";
            if ("&&".equals(pair) || "||".equals(pair) || "==".equals(pair)
                    || "!=".equals(pair) || ">=".equals(pair) || "<=".equals(pair)) {
                out.append(pair);
                position += 2;
                operandStart = out.length();
                continue;
            }
            if ("+-*><,".indexOf(ch) >= 0 || ch == '(') {
                out.append(ch);
                position++;
                operandStart = out.length();
                continue;
            }
            if (ch == ')') {
                out.append(ch);
                position++;
                continue;
            }
            if (Character.isLetter(ch) || ch == '_') {
                int end = position + 1;
                while (end < source.length()) {
                    char next = source.charAt(end);
                    if (Character.isLetterOrDigit(next) || next == '_' || next == '.') {
                        end++;
                    } else {
                        break;
                    }
                }
                String name = source.substring(position, end);
                int next = skipWhitespace(source, end);
                String method = state.functionOf(name);
                if (method != null && next < source.length() && source.charAt(next) == '(') {
                    out.append(state.function(method));
                } else {
                    state.requireIdentifier(name);
                    out.append(name);
                }
                position = end;
                continue;
            }
            if (Character.isDigit(ch)) {
                int end = position + 1;
                while (end < source.length()) {
                    char next = source.charAt(end);
                    if (Character.isDigit(next) || next == '.') {
                        end++;
                    } else {
                        break;
                    }
                }
                out.append(source, position, end);
                position = end;
                continue;
            }
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式出现无法识别的字符: " + ch);
        }
        String result = out.toString().trim();
        if (result.isEmpty() || "+-*/&&||==!=><>=".contains(result.substring(result.length() - 1))) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式语法不完整");
        }
        return result;
    }

    private Object normalize(Object value, String source) {
        if (value instanceof Number && !isLengthFunction(source)) {
            return new BigDecimal(value.toString());
        }
        return value;
    }

    private boolean isLengthFunction(String source) {
        String text = stripTerminator(source.trim());
        return startsWithFunction(text, "LEN") && matchingParenthesis(text, 3) == text.length() - 1;
    }

    private boolean startsWithFunction(String text, String name) {
        if (text.length() <= name.length()) {
            return false;
        }
        return text.regionMatches(true, 0, name, 0, name.length())
                && text.charAt(name.length()) == '(';
    }

    private String stripTerminator(String source) {
        String text = source;
        while (text.endsWith(";")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        return text;
    }

    private int skipWhitespace(String source, int position) {
        while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
            position++;
        }
        return position;
    }

    private int scanString(String source, int position) {
        char quote = source.charAt(position);
        int index = position + 1;
        while (index < source.length()) {
            char ch = source.charAt(index++);
            if (ch == '\\' && index < source.length()) {
                index++;
            } else if (ch == quote) {
                return index;
            }
        }
        throw error(JQuickErrorCode.PARAM_INVALID, "字符串字面量缺少结束引号");
    }

    private int matchingParenthesis(String source, int open) {
        int depth = 0;
        for (int index = open; index < source.length(); index++) {
            char ch = source.charAt(index);
            if (ch == '"' || ch == '\'') {
                index = scanString(source, index) - 1;
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
                if (depth == 0) {
                    return index;
                }
            }
        }
        throw error(JQuickErrorCode.PARAM_INVALID, "表达式括号不匹配");
    }

    private int endOfTerm(String source, int position) {
        if (position >= source.length()) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式意外结束");
        }
        char ch = source.charAt(position);
        if (ch == '(') {
            return matchingParenthesis(source, position) + 1;
        }
        if (ch == '$' && position + 1 < source.length() && source.charAt(position + 1) == '{') {
            int end = source.indexOf('}', position + 2);
            if (end < 0) {
                throw error(JQuickErrorCode.PARAM_INVALID, "变量引用缺少结束符");
            }
            return end + 1;
        }
        if (ch == '"' || ch == '\'') {
            return scanString(source, position);
        }
        int end = position;
        while (end < source.length()) {
            char next = source.charAt(end);
            if (Character.isDigit(next) || next == '.') {
                end++;
            } else {
                break;
            }
        }
        if (end == position) {
            end = position;
            while (end < source.length()) {
                char next = source.charAt(end);
                if (Character.isLetterOrDigit(next) || next == '_' || next == '.') {
                    end++;
                } else {
                    break;
                }
            }
        }
        if (end == position) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式出现非法操作数");
        }
        return end;
    }

    private String[] splitArguments(String source) {
        List<String> arguments = new ArrayList<String>();
        int depth = 0;
        int start = 0;
        for (int index = 0; index < source.length(); index++) {
            char ch = source.charAt(index);
            if (ch == '"' || ch == '\'') {
                index = scanString(source, index) - 1;
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (ch == ',' && depth == 0) {
                arguments.add(source.substring(start, index).trim());
                start = index + 1;
            }
        }
        arguments.add(source.substring(start).trim());
        return arguments.toArray(new String[0]);
    }

    private boolean truth(Object value) {
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString()).compareTo(BigDecimal.ZERO) != 0;
        }
        throw error(JQuickErrorCode.PARAM_INVALID, "表达式条件需要布尔结果");
    }

    private JQuickBIException findBiException(Throwable failure) {
        Throwable current = failure;
        while (current != null) {
            if (current instanceof JQuickBIException) {
                return (JQuickBIException) current;
            }
            current = current.getCause();
        }
        return null;
    }

    private JQuickBIException error(JQuickErrorCode code, String message) {
        return JQuickBIException.of(code, message);
    }

    private static final class State {

        private static final Map<String, String> FUNCTION_METHODS = new LinkedHashMap<String, String>();

        static {
            FUNCTION_METHODS.put("IF", "choose");
            FUNCTION_METHODS.put("ABS", "abs");
            FUNCTION_METHODS.put("ROUND", "round");
            FUNCTION_METHODS.put("MAX", "max");
            FUNCTION_METHODS.put("MIN", "min");
            FUNCTION_METHODS.put("LEN", "len");
            FUNCTION_METHODS.put("NOT", "not");
            FUNCTION_METHODS.put("DIV", "div");
        }

        private final Map<String, Object> sourceVariables;

        private final Map<String, Object> engineVariables = new LinkedHashMap<String, Object>();

        private final String alias;

        private int aliasSequence;

        private State(Map<String, Object> sourceVariables) {
            this.sourceVariables = sourceVariables == null
                    ? Collections.<String, Object>emptyMap() : sourceVariables;
            String candidate = "__biExprFunctions";
            while (this.sourceVariables.containsKey(candidate)) {
                candidate = candidate + "_";
            }
            this.alias = candidate;
            this.engineVariables.putAll(this.sourceVariables);
            this.engineVariables.put(candidate, new JQuickExpressionFunctions());
        }

        private String function(String method) {
            return alias + "." + method;
        }

        private String functionOf(String name) {
            return FUNCTION_METHODS.get(name.toUpperCase(Locale.ROOT));
        }

        private void requireIdentifier(String name) {
            if ("true".equalsIgnoreCase(name) || "false".equalsIgnoreCase(name) || "null".equalsIgnoreCase(name)) {
                return;
            }
            if (sourceVariables.containsKey(name) || engineVariables.containsKey(name)) {
                return;
            }
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式变量不存在: " + name);
        }

        private String reference(String name) {
            if (name == null || name.trim().isEmpty() || !name.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
                throw error(JQuickErrorCode.PARAM_INVALID, "变量引用名称非法: " + name);
            }
            Object value = resolve(name);
            String candidate = "_biV" + aliasSequence++;
            while (engineVariables.containsKey(candidate) || sourceVariables.containsKey(candidate)) {
                candidate = "_biV" + aliasSequence++;
            }
            engineVariables.put(candidate, value);
            return candidate;
        }

        private Object resolve(String name) {
            if (sourceVariables.containsKey(name)) {
                return sourceVariables.get(name);
            }
            Object current = sourceVariables;
            for (String part : name.split("\\.")) {
                if (!(current instanceof Map)) {
                    return null;
                }
                Map<?, ?> map = (Map<?, ?>) current;
                if (!map.containsKey(part)) {
                    return null;
                }
                current = map.get(part);
            }
            return null;
        }

        private static JQuickBIException error(JQuickErrorCode code, String message) {
            return JQuickBIException.of(code, message);
        }
    }
}
