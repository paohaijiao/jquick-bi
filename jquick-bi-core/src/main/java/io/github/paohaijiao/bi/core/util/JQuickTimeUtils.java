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

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * 时间处理工具。统一时间格式与时区换算口径，避免各模块各自解析。
 *
 * <p>线程安全：全部为静态方法，内部不持有可变状态；DateTimeFormatter 为不可变对象。</p>
 */
public final class JQuickTimeUtils {

    /**
     * 标准日期时间格式。
     */
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_PATTERN);

    private JQuickTimeUtils() {
    }

    /**
     * 返回当前 Epoch 毫秒。
     *
     * @return 当前时间戳
     */
    public static long nowMillis() {
        return System.currentTimeMillis();
    }

    /**
     * 按指定模式格式化 Epoch 毫秒。
     *
     * @param epochMillis 时间戳
     * @param pattern     日期时间模式
     * @return 格式化结果
     * @throws JQuickBIException pattern 为空或非法
     */
    public static String format(long epochMillis, String pattern) {
        DateTimeFormatter formatter = formatterOf(pattern);
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault()).format(formatter);
    }

    /**
     * 按标准模式格式化 Epoch 毫秒。
     *
     * @param epochMillis 时间戳
     * @return 格式化结果
     */
    public static String format(long epochMillis) {
        return format(epochMillis, DATETIME_PATTERN);
    }

    /**
     * 按指定模式解析时间字符串。
     *
     * @param text    时间字符串
     * @param pattern 日期时间模式
     * @return Epoch 毫秒
     * @throws JQuickBIException 参数为空或解析失败
     */
    public static long parse(String text, String pattern) {
        if (text == null || text.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "时间字符串不能为空");
        }
        DateTimeFormatter formatter = formatterOf(pattern);
        try {
            LocalDateTime dateTime = LocalDateTime.parse(text.trim(), formatter);
            return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (Exception e) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "时间字符串格式不匹配: " + text, e);
        }
    }

    /**
     * 解析 ISO-8601 时间字符串。
     *
     * @param text ISO-8601 时间字符串
     * @return Epoch 毫秒
     * @throws JQuickBIException 参数为空或解析失败
     */
    public static long parseIso(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "ISO 时间字符串不能为空");
        }
        try {
            return Instant.parse(text.trim()).toEpochMilli();
        } catch (Exception e) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "ISO 时间字符串非法: " + text, e);
        }
    }

    /**
     * 把 Epoch 毫秒转换为 Date。
     *
     * @param epochMillis 时间戳
     * @return Date 实例
     */
    public static Date toDate(long epochMillis) {
        return new Date(epochMillis);
    }

    /**
     * 把 Epoch 毫秒按系统默认时区转换为本地日期时间。
     *
     * @param epochMillis 时间戳
     * @return 本地日期时间
     */
    public static LocalDateTime toLocalDateTime(long epochMillis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
    }

    /**
     * 按指定粒度截断时间。
     *
     * @param epochMillis 时间戳
     * @param granularity 粒度名称：year / quarter / month / week / day / hour / minute / second
     * @return 截断后的时间戳
     * @throws JQuickBIException 粒度不受支持
     */
    public static long truncate(long epochMillis, String granularity) {
        if (granularity == null || granularity.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "时间粒度不能为空");
        }
        LocalDateTime value = toLocalDateTime(epochMillis);
        String key = granularity.trim().toLowerCase();
        LocalDateTime truncated;
        if ("year".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.DAYS).withDayOfYear(1);
        } else if ("quarter".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.DAYS).withDayOfYear(1).withMonth(((value.getMonthValue() - 1) / 3) * 3 + 1);
        } else if ("month".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.DAYS).withDayOfMonth(1);
        } else if ("week".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.DAYS).minusDays(value.getDayOfWeek().getValue() - 1L);
        } else if ("day".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.DAYS);
        } else if ("hour".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.HOURS);
        } else if ("minute".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.MINUTES);
        } else if ("second".equals(key)) {
            truncated = value.truncatedTo(ChronoUnit.SECONDS);
        } else {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "不支持的时间粒度: " + granularity);
        }
        return truncated.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private static DateTimeFormatter formatterOf(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "日期时间模式不能为空");
        }
        try {
            return DateTimeFormatter.ofPattern(pattern);
        } catch (IllegalArgumentException e) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "日期时间模式非法: " + pattern, e);
        }
    }
}
