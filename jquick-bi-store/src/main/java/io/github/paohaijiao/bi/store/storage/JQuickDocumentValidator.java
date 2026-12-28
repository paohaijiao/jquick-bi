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

import java.util.Map;

/**
 * 存储文档结构校验。
 */
public final class JQuickDocumentValidator {

    private JQuickDocumentValidator() {
    }

    /**
     * 校验命名空间、键与文档结构
     */
    public static void validate(String namespace, String key, Map<String, Object> document) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        JQuickStoreKeys.validate(key, "文档键");
        if (document == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "存储文档不能为 null");
        }
        JQuickDocumentCodec.toJson(document);
    }

    /**
     * 校验版本号。
     *
     * @param version 版本号
     */
    public static void validateVersion(long version) {
        if (version <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "版本号必须大于 0");
        }
    }
}
