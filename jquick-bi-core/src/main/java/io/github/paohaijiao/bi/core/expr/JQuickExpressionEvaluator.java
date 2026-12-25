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

import com.github.paohaijiao.parser.JQuickJavaLexer;
import com.github.paohaijiao.parser.JQuickJavaParser;
import com.github.paohaijiao.spi.anno.Priority;
import com.github.paohaijiao.xml.JQuickJava;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 基于 jquick-java 的表达式求值实现。
 */
@Priority(200)
public class JQuickExpressionEvaluator implements JQuickEvaluator {

    /**
     * 底层脚本引擎持有共享静态上下文，求值阶段需要串行化以保证实例线程安全。
     */
    private static final Object ENGINE_LOCK = new Object();

    private static final BaseErrorListener STRICT_SYNTAX = new BaseErrorListener() {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
            throw new SyntaxFailure(msg);
        }
    };

    @Override
    public Object evaluate(String source, Map<String, Object> variables, JQuickBIContext context) {
        if (source == null || source.trim().isEmpty()) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        }
        if (variables == null) {
            throw error(JQuickErrorCode.PARAM_REQUIRED, "表达式变量表不能为 null");
        }
        String script = "return " + stripTerminator(source.trim()) + ";";
        validateSyntax(script);
        Map<String, Object> engineVariables = new LinkedHashMap<String, Object>(variables);
        Object value;
        try {
            synchronized (ENGINE_LOCK) {
                value = JQuickJava.create().variables(engineVariables).execute(script);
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
        if (value == null) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式求值失败");
        }
        return normalize(value);
    }

    private void validateSyntax(String script) {
        try {
            JQuickJavaLexer lexer = new JQuickJavaLexer(CharStreams.fromString(script));
            lexer.removeErrorListeners();
            lexer.addErrorListener(STRICT_SYNTAX);
            JQuickJavaParser parser = new JQuickJavaParser(new CommonTokenStream(lexer));
            parser.removeErrorListeners();
            parser.addErrorListener(STRICT_SYNTAX);
            parser.program();
        } catch (SyntaxFailure failure) {
            throw error(JQuickErrorCode.PARAM_INVALID, "表达式语法不完整: " + failure.getMessage());
        }
    }

    private String stripTerminator(String source) {
        String text = source;
        while (text.endsWith(";")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        return text;
    }

    private Object normalize(Object value) {
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        return value;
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

    private static final class SyntaxFailure extends RuntimeException {
        SyntaxFailure(String message) {
            super(message);
        }
    }
}
