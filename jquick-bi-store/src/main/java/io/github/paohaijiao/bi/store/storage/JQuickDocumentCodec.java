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
package io.github.paohaijiao.bi.store.storage;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.util.JQuickJsonUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * 存储文档与 JSON 文本之间的转换。输出统一为普通 Map / List 树，避免暴露 JSON 库类型。
 */
public final class JQuickDocumentCodec {

    private JQuickDocumentCodec() {
    }

    /**
     * 序列化文档
     *
     * @param document 文档，不可为 null
     * @return JSON 文本
     */
    public static String toJson(Map<String, Object> document) {
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "存储文档不能为 null");
        }
        for (Map.Entry<String, Object> entry : document.entrySet()) {
            if (entry.getKey() == null || entry.getKey().trim().isEmpty()) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "存储文档键不能为空");
            }
        }
        try {
            return JQuickJsonUtils.toJson(document);
        } catch (RuntimeException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "存储文档序列化失败: " + failure.getMessage(), failure);
        }
    }

    /**
     * 解析文档
     */
    public static Map<String, Object> fromJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "存储文档内容为空");
        }
        Object tree = JQuickJsonUtils.fromJson(json, Object.class);
        Map<String, Object> result = asMap(plain(tree));
        if (result == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "存储文档不是对象结构");
        }
        return result;
    }

    /**
     * 把对象转换为普通文档树
     */
    public static Map<String, Object> toDocument(Object value) {
        if (value == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "待存储对象不能为 null");
        }
        return asMap(plain(JQuickJsonUtils.toObject(value)));
    }

    /**
     * 把文档树还原为对象
     */
    public static <T> T fromDocument(Map<String, Object> document, Class<T> type) {
        return JQuickJsonUtils.fromJson(toJson(document), type);
    }

    /**
     * 深拷贝文档树
     */
    public static Map<String, Object> copy(Map<String, Object> document) {
        return document == null ? null : asMap(plain(document));
    }

    /**
     * 递归转换为普通 Map / List 树
     */
    @SuppressWarnings("unchecked")
    public static Object plain(Object value) {
        if (value instanceof Map<?, ?>) {
            Map<String, Object> result = new LinkedHashMap<String, Object>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                result.put(String.valueOf(entry.getKey()), plain(entry.getValue()));
            }
            return result;
        }
        if (value instanceof Collection<?>) {
            List<Object> result = new ArrayList<Object>();
            for (Object item : (Collection<?>) value) {
                result.add(plain(item));
            }
            return result;
        }
        if (value != null && value.getClass().isArray()) {
            int length = java.lang.reflect.Array.getLength(value);
            List<Object> result = new ArrayList<Object>(length);
            for (int i = 0; i < length; i++) {
                result.add(plain(java.lang.reflect.Array.get(value, i)));
            }
            return result;
        }
        if (value instanceof BigDecimal) {
            BigDecimal decimal = (BigDecimal) value;
            if (decimal.scale() == 0) {
                try {
                    long number = decimal.longValueExact();
                    if (number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE) {
                        return Integer.valueOf((int) number);
                    }
                    return Long.valueOf(number);
                } catch (ArithmeticException ignored) {
                    return decimal;
                }
            }
        }
        if (value instanceof Long) {
            long number = ((Long) value).longValue();
            if (number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE) {
                return Integer.valueOf((int) number);
            }
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        if (value == null) {
            return null;
        }
        if (!(value instanceof Map<?, ?>)) {
            return null;
        }
        return (Map<String, Object>) value;
    }
}
