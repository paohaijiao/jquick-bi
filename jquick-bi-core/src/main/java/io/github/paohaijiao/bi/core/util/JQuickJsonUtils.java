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

import com.github.paohaijiao.factory.JSONSerializerFactory;
import com.github.paohaijiao.model.JSONArray;
import com.github.paohaijiao.model.JSONObject;
import com.github.paohaijiao.serializer.JSONSerializer;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.lang.reflect.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 基于 jquick-json 的 JSON 封装。提供跨模块统一的序列化入口与可还原的对象树转换。
 *
 * <p>转换规则：POJO 按字段树映射，集合与映射按泛型递归转换，枚举按名称转换，日期按
 * Epoch 毫秒转换。接口类型字段无法凭 JSON 还原到具体类，还原时按 null 处理，由调用方装配实现。</p>
 *
 * <p>解析阶段会保留 JSON 中的 false 字面量，避免底层解析器将 false 与 true 等同处理。</p>
 *
 * <p>线程安全：全部方法为静态方法，不持有可变共享状态。</p>
 */
public final class JQuickJsonUtils {

    private static final JSONSerializer SERIALIZER = JSONSerializerFactory.getDefaultSerializer();
    private static final String FALSE_TOKEN = "__JQUICK_BI_JSON_FALSE__";

    private JQuickJsonUtils() {
    }

    /**
     * 把对象序列化为 JSON 字符串。
     *
     * @param value 任意对象，允许为 null
     * @return JSON 字符串
     * @throws JQuickBIException 对象无法序列化
     */
    public static String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String) {
            return "\"" + JSONObject.escape((String) value) + "\"";
        }
        Object tree = toTree(value);
        if (tree == null) {
            return "null";
        }
        if (tree instanceof JSONObject || tree instanceof JSONArray) {
            return tree.toString();
        }
        return SERIALIZER.serialize(tree);
    }

    /**
     * 把对象转换为 jquick-json 对象树。对象必须是 POJO 或 Map。
     *
     * @param value 对象，不可为 null
     * @return JSON 对象树
     * @throws JQuickBIException value 为 null 或不是对象结构
     */
    public static JSONObject toObject(Object value) {
        if (value == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "待转换对象不能为 null");
        }
        Object tree = toTree(value);
        if (!(tree instanceof JSONObject)) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "对象无法转换为 JSON 对象树");
        }
        return (JSONObject) tree;
    }

    /**
     * 从 JSON 字符串还原对象。
     *
     * @param json JSON 字符串，不可为空
     * @param type 目标类型，不可为 null
     * @param <T>  目标类型
     * @return 还原后的对象，JSON 为 null 时返回 null
     * @throws JQuickBIException 参数为空、JSON 非法或类型无法实例化
     */
    public static <T> T fromJson(String json, Class<T> type) {
        if (json == null || json.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "JSON 字符串不能为空");
        }
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "目标类型不能为 null");
        }
        String trimmed = json.trim();
        if ("null".equals(trimmed)) {
            return null;
        }
        if (type == String.class) {
            return type.cast(unquote(trimmed));
        }
        Object tree = parseTree(trimmed);
        if (tree == null) {
            return null;
        }
        return type.cast(convert(tree, type));
    }

    /**
     * 从 JSON 对象树还原对象。
     *
     * @param object JSON 对象树
     * @param type   目标类型
     * @param <T>    目标类型
     * @return 还原后的对象
     * @throws JQuickBIException 参数为空或类型无法实例化
     */
    public static <T> T fromObject(JSONObject object, Class<T> type) {
        if (object == null || type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "JSON 对象与目标类型均不能为 null");
        }
        return type.cast(fromTreeToBean(object, type));
    }

    /**
     * 对 JSON 字符串做缩进格式化。
     *
     * @param json   JSON 字符串
     * @param indent 缩进空格数
     * @return 格式化后的字符串，输入非法时原样返回
     */
    public static String prettyPrint(String json, int indent) {
        if (json == null) {
            return null;
        }
        int safeIndent = indent < 1 ? 2 : indent;
        StringBuilder out = new StringBuilder();
        int level = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                out.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
                out.append(c);
            } else if (c == '{' || c == '[') {
                out.append(c).append('\n');
                level++;
                appendIndent(out, level, safeIndent);
            } else if (c == '}' || c == ']') {
                out.append('\n');
                level = Math.max(0, level - 1);
                appendIndent(out, level, safeIndent);
                out.append(c);
            } else if (c == ',') {
                out.append(c).append('\n');
                appendIndent(out, level, safeIndent);
            } else if (c == ':') {
                out.append(": ");
            } else if (!Character.isWhitespace(c)) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static void appendIndent(StringBuilder out, int level, int indent) {
        for (int i = 0; i < level * indent; i++) {
            out.append(' ');
        }
    }

    private static Object parseTree(String json) {
        String normalized = maskFalseLiterals(json);
        if (normalized.startsWith("{")) {
            JSONObject object = SERIALIZER.deserialize(normalized, JSONObject.class);
            if (object == null) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "JSON 对象解析失败");
            }
            restoreFalseLiterals(object);
            return object;
        }
        if (normalized.startsWith("[")) {
            JSONArray array = SERIALIZER.deserialize(normalized, JSONArray.class);
            if (array == null) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID, "JSON 数组解析失败");
            }
            restoreFalseLiterals(array);
            return array;
        }
        if ("true".equalsIgnoreCase(json) || "false".equalsIgnoreCase(json)) {
            return Boolean.valueOf(json);
        }
        try {
            return Long.valueOf(json);
        } catch (NumberFormatException ignored) {
            try {
                return Double.valueOf(json);
            } catch (NumberFormatException ignoredAgain) {
                return json;
            }
        }
    }

    private static String maskFalseLiterals(String json) {
        StringBuilder out = new StringBuilder(json.length());
        boolean inString = false;
        boolean escaped = false;
        int index = 0;
        while (index < json.length()) {
            char current = json.charAt(index);
            if (inString) {
                out.append(current);
                if (escaped) {
                    escaped = false;
                } else if (current == '\\') {
                    escaped = true;
                } else if (current == '"') {
                    inString = false;
                }
                index++;
            } else if (current == '"') {
                inString = true;
                out.append(current);
                index++;
            } else if (json.startsWith("false", index) && !isTokenPart(json, index, 5)) {
                out.append('"').append(FALSE_TOKEN).append('"');
                index += 5;
            } else {
                out.append(current);
                index++;
            }
        }
        return out.toString();
    }

    private static boolean isTokenPart(String text, int start, int length) {
        char before = start == 0 ? ' ' : text.charAt(start - 1);
        char after = start + length >= text.length() ? ' ' : text.charAt(start + length);
        return isTokenChar(before) || isTokenChar(after);
    }

    private static boolean isTokenChar(char value) {
        return Character.isLetterOrDigit(value) || value == '_' || value == '$';
    }

    @SuppressWarnings("unchecked")
    private static void restoreFalseLiterals(Object tree) {
        if (tree instanceof Map<?, ?>) {
            Map<Object, Object> map = (Map<Object, Object>) tree;
            for (Map.Entry<Object, Object> entry : map.entrySet()) {
                Object value = entry.getValue();
                if (FALSE_TOKEN.equals(value)) {
                    map.put(entry.getKey(), Boolean.FALSE);
                } else {
                    restoreFalseLiterals(value);
                }
            }
        } else if (tree instanceof List<?>) {
            List<Object> list = (List<Object>) tree;
            for (int i = 0; i < list.size(); i++) {
                Object value = list.get(i);
                if (FALSE_TOKEN.equals(value)) {
                    list.set(i, Boolean.FALSE);
                } else {
                    restoreFalseLiterals(value);
                }
            }
        }
    }

    private static String unquote(String text) {
        if (text.length() >= 2 && text.charAt(0) == '"' && text.charAt(text.length() - 1) == '"') {
            String body = text.substring(1, text.length() - 1);
            return body.replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t");
        }
        return text;
    }

    private static Object toTree(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof JSONObject || value instanceof JSONArray
                || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        if (value instanceof Character) {
            return String.valueOf(value);
        }
        if (value instanceof Enum<?>) {
            return ((Enum<?>) value).name();
        }
        if (value instanceof Date) {
            return ((Date) value).getTime();
        }
        if (value instanceof Instant || value instanceof LocalDateTime) {
            return value.toString();
        }
        if (value instanceof BigDecimal) {
            return value.toString();
        }
        if (value instanceof Map<?, ?> && !isCoreType(value.getClass())) {
            JSONObject object = new JSONObject();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                object.put(String.valueOf(entry.getKey()), toTree(entry.getValue()));
            }
            return object;
        }
        if (value instanceof Collection<?>) {
            JSONArray array = new JSONArray();
            for (Object item : (Collection<?>) value) {
                array.add(toTree(item));
            }
            return array;
        }
        if (value.getClass().isArray()) {
            JSONArray array = new JSONArray();
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                array.add(toTree(Array.get(value, i)));
            }
            return array;
        }
        JSONObject object = new JSONObject();
        for (Field field : fieldsOf(value.getClass())) {
            if (skip(field)) {
                continue;
            }
            try {
                field.setAccessible(true);
                Object fieldValue = field.get(value);
                if (fieldValue != null) {
                    object.put(field.getName(), toTree(fieldValue));
                }
            } catch (IllegalAccessException e) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                        "读取字段失败: " + field.getName(), e);
            }
        }
        return object;
    }

    private static boolean isCoreType(Class<?> type) {
        Package pkg = type.getPackage();
        return pkg != null && pkg.getName().startsWith("io.github.paohaijiao.bi.core.");
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        Set<String> names = new LinkedHashSet<String>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (names.add(field.getName())) {
                    fields.add(field);
                }
            }
            current = current.getSuperclass();
        }
        return fields;
    }

    private static boolean skip(Field field) {
        int modifiers = field.getModifiers();
        return Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers) || field.isSynthetic();
    }

    private static Object convert(Object tree, Type targetType) {
        if (tree == null) {
            return null;
        }
        if (targetType instanceof ParameterizedType) {
            ParameterizedType parameterized = (ParameterizedType) targetType;
            Class<?> raw = (Class<?>) parameterized.getRawType();
            Type[] arguments = parameterized.getActualTypeArguments();
            if (Collection.class.isAssignableFrom(raw)) {
                Collection<Object> result = Set.class.isAssignableFrom(raw)
                        ? new LinkedHashSet<Object>() : new ArrayList<Object>();
                for (Object item : asCollection(tree)) {
                    result.add(convert(item, arguments[0]));
                }
                return result;
            }
            if (Map.class.isAssignableFrom(raw)) {
                Map<Object, Object> result = new LinkedHashMap<Object, Object>();
                if (tree instanceof Map<?, ?>) {
                    for (Map.Entry<?, ?> entry : ((Map<?, ?>) tree).entrySet()) {
                        result.put(convert(entry.getKey(), arguments[0]), convert(entry.getValue(), arguments[1]));
                    }
                }
                return result;
            }
            return convert(tree, raw);
        }
        Class<?> type = (Class<?>) targetType;
        if (type == Object.class) {
            return normalize(tree);
        }
        if (type == String.class) {
            return tree instanceof String ? tree : String.valueOf(normalize(tree));
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.valueOf(String.valueOf(normalize(tree)));
        }
        if (type == BigDecimal.class) {
            return new BigDecimal(String.valueOf(normalize(tree)));
        }
        if (type.isEnum()) {
            return convertToEnum((Class<?>) type, String.valueOf(normalize(tree)));
        }
        if (Date.class.isAssignableFrom(type)) {
            return convertToDate(tree);
        }
        if (Instant.class.isAssignableFrom(type)) {
            return Instant.parse(String.valueOf(normalize(tree)));
        }
        if (LocalDateTime.class.isAssignableFrom(type)) {
            return LocalDateTime.parse(String.valueOf(normalize(tree)));
        }
        if (type == JSONObject.class && tree instanceof Map<?, ?>) {
            JSONObject object = new JSONObject();
            object.putAll((Map<String, Object>) tree);
            return object;
        }
        if (type == JSONArray.class && tree instanceof Collection<?>) {
            return new JSONArray(new ArrayList<Object>((Collection<?>) tree));
        }
        if (Map.class.isAssignableFrom(type) && !isCoreType(type)) {
            Map<Object, Object> result = new LinkedHashMap<Object, Object>();
            if (tree instanceof Map<?, ?>) {
                result.putAll((Map<Object, Object>) tree);
            }
            return result;
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>(asCollection(tree));
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        if (tree instanceof Map<?, ?>) {
            return fromTreeToBean((Map<String, Object>) tree, type);
        }
        return null;
    }

    private static Object convertToEnum(Class<?> type, String name) {
        try {
            return Enum.valueOf((Class<? extends Enum>) type, name);
        } catch (IllegalArgumentException e) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                    "枚举值不受支持: " + type.getSimpleName() + "." + name, e);
        }
    }

    private static Date convertToDate(Object tree) {
        if (tree instanceof Number) {
            return new Date(((Number) tree).longValue());
        }
        String text = String.valueOf(tree);
        try {
            return new Date(Long.parseLong(text));
        } catch (NumberFormatException ignored) {
            return Date.from(Instant.parse(text));
        }
    }

    private static Object normalize(Object tree) {
        if (tree instanceof JSONObject) {
            return new LinkedHashMap<String, Object>((JSONObject) tree);
        }
        if (tree instanceof JSONArray) {
            return new ArrayList<Object>((JSONArray) tree);
        }
        return tree;
    }

    private static List<Object> asCollection(Object tree) {
        if (tree instanceof Collection<?>) {
            return new ArrayList<Object>((Collection<?>) tree);
        }
        List<Object> single = new ArrayList<Object>(1);
        single.add(tree);
        return single;
    }

    private static <T> T fromTreeToBean(Map<String, Object> tree, Class<T> type) {
        T instance;
        try {
            instance = type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                    "类型无法实例化，需提供无参构造方法: " + type.getName(), e);
        }
        for (Field field : fieldsOf(type)) {
            if (skip(field) || !tree.containsKey(field.getName())) {
                continue;
            }
            Object converted = convert(tree.get(field.getName()), field.getGenericType());
            if (converted == null) {
                continue;
            }
            try {
                field.setAccessible(true);
                field.set(instance, converted);
            } catch (IllegalAccessException | IllegalArgumentException e) {
                throw JQuickBIException.of(JQuickErrorCode.CONFIG_INVALID,
                        "写入字段失败: " + type.getSimpleName() + "." + field.getName(), e);
            }
        }
        return instance;
    }
}
