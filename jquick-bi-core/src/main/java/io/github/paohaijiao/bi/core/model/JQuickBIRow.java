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
package io.github.paohaijiao.bi.core.model;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 查询结果行。
 *
 * <p>继承 javelin-core 的行实现，复用其类型转换、转换器与转 Bean 能力；本类补充列名顺序、
 * 下标取值与不可变视图。父类以 HashMap 保存数据，列顺序由本类单独维护。</p>
 *
 * <p>线程安全：{@link #immutableCopy()} 返回不可变视图；原始实例由调用方约束并发写入。</p>
 */
public class JQuickBIRow extends com.github.paohaijiao.statement.JQuickRow {

    private List<String> columnNames = new ArrayList<String>();

    private boolean immutable;

    /**
     * 构造空行。
     */
    public JQuickBIRow() {
        super();
    }

    /**
     * 构造数据行。
     *
     * @param columnNames 列名清单，不可为 null
     * @param values      按列名顺序排列的取值，不可为 null
     * @throws JQuickBIException 参数为空或列数不一致
     */
    public JQuickBIRow(List<String> columnNames, List<Object> values) {
        super();
        if (columnNames == null || values == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "列名清单与取值清单均不能为 null");
        }
        if (columnNames.size() != values.size()) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                    "列数与取值数不一致: " + columnNames.size() + " / " + values.size());
        }
        this.columnNames = new ArrayList<String>(columnNames);
        for (int i = 0; i < columnNames.size(); i++) {
            super.put(columnNames.get(i), values.get(i));
        }
    }

    /**
     * 返回列名清单的不可变视图。
     *
     * @return 列名清单
     */
    public List<String> getColumnNames() {
        return Collections.unmodifiableList(columnNames);
    }

    /**
     * 设置列名清单。
     *
     * @param columnNames 列名清单，不可为 null
     */
    public void setColumnNames(List<String> columnNames) {
        checkMutable();
        if (columnNames == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "列名清单不能为 null");
        }
        this.columnNames = new ArrayList<String>(columnNames);
    }

    /**
     * 返回按列名顺序排列的取值清单。
     *
     * @return 取值清单
     */
    public List<Object> getValues() {
        List<Object> values = new ArrayList<Object>(columnNames.size());
        for (String name : columnNames) {
            values.add(super.get(name));
        }
        return Collections.unmodifiableList(values);
    }

    /**
     * 设置取值清单，按键覆盖父类数据。
     *
     * @param values 取值清单，不可为 null 且列数需一致
     * @throws JQuickBIException 参数为空或列数不一致
     */
    public void setValues(List<Object> values) {
        checkMutable();
        if (values == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "取值清单不能为 null");
        }
        if (values.size() != columnNames.size()) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                    "列数与取值数不一致: " + columnNames.size() + " / " + values.size());
        }
        super.clear();
        for (int i = 0; i < columnNames.size(); i++) {
            super.put(columnNames.get(i), values.get(i));
        }
    }

    /**
     * 返回列数。
     *
     * @return 列数
     */
    @Override
    public int size() {
        return columnNames.size();
    }

    /**
     * 返回列名对应的下标。
     *
     * @param name 列名
     * @return 从 0 开始的下标
     * @throws JQuickBIException 列名不存在
     */
    public int indexOf(String name) {
        int index = columnNames.indexOf(name);
        if (index < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "结果集中不存在列: " + name);
        }
        return index;
    }

    /**
     * 按下标返回原始取值。
     *
     * @param index 从 0 开始的下标
     * @return 原始取值，可能为 null
     * @throws JQuickBIException 下标越界
     */
    public Object get(int index) {
        if (index < 0 || index >= columnNames.size()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "结果列下标越界: " + index);
        }
        return super.get(columnNames.get(index));
    }

    /**
     * 按列名返回原始取值。
     *
     * @param name 列名
     * @return 原始取值，可能为 null
     * @throws JQuickBIException 列名不存在
     */
    public Object get(String name) {
        return get(indexOf(name));
    }

    /**
     * 返回字符串取值，null 转换为空字符串。
     *
     * @param name 列名
     * @return 字符串取值
     */
    @Override
    public String getString(String name) {
        return asString(get(name));
    }

    /**
     * 返回整数取值。
     *
     * @param name 列名
     * @return 整数取值，null 返回 null
     * @throws JQuickBIException 取值无法转换为整数
     */
    public Integer getInteger(String name) {
        return asInteger(get(name), name);
    }

    /**
     * 返回长整数取值。
     *
     * @param name 列名
     * @return 长整数取值，null 返回 null
     * @throws JQuickBIException 取值无法转换为长整数
     */
    @Override
    public Long getLong(String name) {
        return asLong(get(name), name);
    }

    /**
     * 返回双精度取值。
     *
     * @param name 列名
     * @return 双精度取值，null 返回 null
     * @throws JQuickBIException 取值无法转换为数值
     */
    @Override
    public Double getDouble(String name) {
        return asDouble(get(name), name);
    }

    /**
     * 返回高精度数值取值。
     *
     * @param name 列名
     * @return 高精度数值取值，null 返回 null
     * @throws JQuickBIException 取值无法转换为数值
     */
    public BigDecimal getBigDecimal(String name) {
        Object value = get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "列 " + name + " 不是数值类型", e);
        }
    }

    /**
     * 返回布尔取值。
     *
     * @param name 列名
     * @return 布尔取值，null 返回 null
     * @throws JQuickBIException 取值无法转换为布尔值
     */
    @Override
    public Boolean getBoolean(String name) {
        Object value = get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        String text = String.valueOf(value);
        if ("1".equals(text) || "true".equalsIgnoreCase(text) || "yes".equalsIgnoreCase(text)) {
            return Boolean.TRUE;
        }
        if ("0".equals(text) || "false".equalsIgnoreCase(text) || "no".equalsIgnoreCase(text)) {
            return Boolean.FALSE;
        }
        throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "列 " + name + " 不是布尔类型");
    }

    /**
     * 返回日期取值，兼容 Date、毫秒时间戳与 ISO-8601 字符串。更多格式可用父类方法。
     *
     * @param name 列名
     * @return 日期取值，null 返回 null
     * @throws JQuickBIException 取值无法转换为日期
     */
    @Override
    public Date getDate(String name) {
        Object value = get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof Date) {
            return new Date(((Date) value).getTime());
        }
        if (value instanceof Number) {
            return new Date(((Number) value).longValue());
        }
        try {
            return Date.from(Instant.parse(String.valueOf(value)));
        } catch (Exception e) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "列 " + name + " 不是日期类型", e);
        }
    }

    /**
     * 返回本地日期时间取值。
     *
     * @param name 列名
     * @return 本地日期时间，null 返回 null
     * @throws JQuickBIException 取值无法转换为日期时间
     */
    @Override
    public LocalDateTime getLocalDateTime(String name) {
        Date date = getDate(name);
        return date == null ? null : LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * 按目标类型取值，类型不匹配时抛出业务异常而非静默返回 null。
     *
     * @param name 列名
     * @param type 目标类型，不可为 null
     * @param <T>  目标类型
     * @return 取值，列值为 null 时返回 null
     * @throws JQuickBIException 类型不匹配或参数为空
     */
    @Override
    public <T> T getAs(String name, Class<T> type) {
        if (type == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "目标类型不能为 null");
        }
        Object value = get(name);
        if (value == null) {
            return null;
        }
        if (!type.isInstance(value)) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH,
                    "列 " + name + " 无法转换为 " + type.getSimpleName());
        }
        return type.cast(value);
    }

    /**
     * 返回本地日期，复用父类的多格式解析能力。
     *
     * @param name 列名
     * @return 本地日期，取值不可解析时返回 null
     */
    @Override
    public LocalDate getLocalDate(String name) {
        return super.getLocalDate(name);
    }

    /**
     * 返回时间戳，复用父类的多格式解析能力。
     *
     * @param name 列名
     * @return 时间戳，取值不可解析时返回 null
     */
    @Override
    public Instant getInstant(String name) {
        return super.getInstant(name);
    }

    /**
     * 判断指定列的取值是否为 null。
     *
     * @param name 列名
     * @return 为 null 返回 true
     * @throws JQuickBIException 列名不存在
     */
    @Override
    public boolean isNull(String name) {
        return get(name) == null;
    }

    /**
     * 返回按列名组织的映射，键顺序与列定义一致。
     *
     * @return 不可修改的映射
     */
    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (String name : columnNames) {
            result.put(name, super.get(name));
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * 返回不可变行视图，后续对原行的修改不影响该视图。
     *
     * @return 不可变行
     */
    public JQuickBIRow immutableCopy() {
        JQuickBIRow copy = new JQuickBIRow(columnNames, getValues());
        copy.columnNames = Collections.unmodifiableList(new ArrayList<String>(columnNames));
        copy.immutable = true;
        return copy;
    }

    /**
     * 返回行是否不可变。
     *
     * @return 不可变返回 true
     */
    public boolean isImmutable() {
        return immutable;
    }

    @Override
    public Object put(String key, Object value) {
        checkMutable();
        return super.put(key, value);
    }

    @Override
    public Object remove(Object key) {
        checkMutable();
        return super.remove(key);
    }

    @Override
    public void putAll(Map<? extends String, ?> values) {
        checkMutable();
        super.putAll(values);
    }

    @Override
    public void clear() {
        checkMutable();
        super.clear();
    }

    private void checkMutable() {
        if (immutable) {
            throw new UnsupportedOperationException("不可变行视图不支持写入");
        }
    }

    private static String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static Integer asInteger(Object value, String name) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "列 " + name + " 不是整数类型", e);
        }
    }

    private static Long asLong(Object value, String name) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "列 " + name + " 不是长整数类型", e);
        }
    }

    private static Double asDouble(Object value, String name) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw JQuickBIException.of(JQuickErrorCode.QUERY_RESULT_MISMATCH, "列 " + name + " 不是数值类型", e);
        }
    }
}
