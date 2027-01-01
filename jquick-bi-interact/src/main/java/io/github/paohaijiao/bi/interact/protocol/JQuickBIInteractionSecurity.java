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
package io.github.paohaijiao.bi.interact.protocol;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collection;
import java.util.Locale;

/**
 * 交互参数基础校验。所有文本参数在分发前经过此处检查。
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickBIInteractionSecurity {

    private static final String[] FORBIDDEN_TOKENS = {"<script", "javascript:", "onerror=", "onclick=", "onload=", "<iframe", "<object", "<embed", "data:text/html"
    };

    private JQuickBIInteractionSecurity() {
    }

    /**
     * 校验必填文本
     */
    public static String requireText(String value, String label, int maxLen) {
        String text = requireNullableText(value, label, maxLen);
        if (text == null) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, label + "不能为空");
        }
        return text;
    }

    /**
     * 校验可选文本
     */
    public static String requireNullableText(String value, String label, int maxLen) {
        if (value == null) {
            return null;
        }
        String text = value.trim();
        if (text.length() > maxLen) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, label + "长度超过限制: " + maxLen);
        }
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current < 0x20 && current != '\n' && current != '\r' && current != '\t') {
                throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, label + "包含非法控制字符");
            }
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String token : FORBIDDEN_TOKENS) {
            if (lower.contains(token)) {
                throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, label + "包含不允许的内容");
            }
        }
        return text;
    }

    /**
     * 解析整数参数
     */
    public static int parseInteger(Object value, String label, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        String text = requireNullableText(String.valueOf(value), label, 32);
        if (text == null || text.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException failure) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, label + "不是合法整数: " + text, failure);
        }
    }

    /**
     * 解析长整数参数
     */
    public static long parseLong(Object value, String label, long defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        String text = requireNullableText(String.valueOf(value), label, 40);
        if (text == null || text.isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException failure) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, label + "不是合法整数: " + text, failure);
        }
    }

    /**
     * 校验重定向地址
     */
    public static String requireRedirectUrl(String value) {
        String text = requireText(value, "redirectUrl", 2048);
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("data:")) {
            throw JQuickBIException.of(JQuickErrorCode.INTERACTION_INVALID, "重定向地址不受支持");
        }
        return text;
    }

    /**
     * 校验标识集合
     */
    public static void requireIds(Collection<?> values, String label) {
        if (values == null) {
            return;
        }
        for (Object value : values) {
            requireText(String.valueOf(value), label, 256);
        }
    }
}
