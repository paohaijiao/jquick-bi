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
package io.github.paohaijiao.bi.store.version;

import io.github.paohaijiao.bi.core.spi.infra.JQuickStorage;
import io.github.paohaijiao.bi.store.storage.JQuickDocumentValidator;
import io.github.paohaijiao.bi.store.storage.JQuickStoreKeys;

import java.util.Map;

/**
 * 默认文档校验：命名空间、文档标识、版本号与文档结构。
 */
public final class JQuickDefaultDocumentPolicy implements JQuickDocumentPolicy {

    @Override
    public void validate(String namespace, String id, long version, Map<String, Object> document, JQuickStorage storage) {
        JQuickStoreKeys.validate(namespace, "命名空间");
        JQuickStoreKeys.validate(id, "文档标识");
        JQuickDocumentValidator.validateVersion(version);
        JQuickDocumentValidator.validate(namespace, JQuickStoreKeys.versionKey(id, version), document);
    }
}
