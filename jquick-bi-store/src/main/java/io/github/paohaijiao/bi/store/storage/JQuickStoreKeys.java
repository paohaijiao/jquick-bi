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

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 存储命名空间与文档键的格式化和安全编码工具。
 */
public final class JQuickStoreKeys {

    private static final int MAX_SEGMENT_LENGTH = 200;

    private JQuickStoreKeys() {
    }

    /**
     * 校验命名空间或文档键
     */
    public static String validate(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, label + "不能为空");
        }
        if (value.length() > MAX_SEGMENT_LENGTH) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, label + "长度不能超过 " + MAX_SEGMENT_LENGTH);
        }
        if (".".equals(value) || "..".equals(value) || value.contains("..")) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, label + "不能包含路径回退片段");
        }
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '/' || ch == '\\' || Character.isISOControl(ch)) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, label + "包含非法字符");
            }
        }
        return value;
    }

    /**
     * 把原始片段编码为安全文件名
     */
    public static String encode(String value) {
        validate(value, "存储片段");
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 还原文件名编码
     */
    public static String decode(String encoded) {
        if (encoded == null || encoded.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "编码片段不能为空");
        }
        try {
            return new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "存储文件名非法: " + encoded, failure);
        }
    }

    /**
     * 生成版本文档键
     */
    public static String versionKey(String id, long version) {
        validate(id, "文档标识");
        if (version <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "版本号必须大于 0");
        }
        return id + "@v" + version;
    }

    /**
     * 生成版本元信息键
     */
    public static String metaKey(String id) {
        validate(id, "文档标识");
        return id + "@meta";
    }
}
