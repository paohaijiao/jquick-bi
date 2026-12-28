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
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 跨后端备份格式。备份内容可从一个后端恢复到另一个后端。
 */
@Data
public class JQuickStoreBackup {

    public static final String FORMAT = "jquick-bi-store";

    public static final String KIND = "jquick-store-backup";

    public static final int CURRENT_VERSION = 1;

    private String kind;

    private String format = FORMAT;

    private int version = CURRENT_VERSION;

    private List<Entry> entries = new ArrayList<Entry>();

    /**
     * 供序列化框架使用。
     */
    public JQuickStoreBackup() {
    }

    /**
     * 构造备份
     */
    public JQuickStoreBackup(List<Entry> entries) {
        this.kind = KIND;
        this.entries = entries == null ? new ArrayList<Entry>() : new ArrayList<Entry>(entries);
    }

    /**
     * 校验备份格式与完整性
     */
    public static void validate(JQuickStoreBackup backup) {
        if (backup == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份内容不能为空");
        }
        if (!KIND.equals(backup.getKind()) || !FORMAT.equals(backup.getFormat())) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份格式不受支持");
        }
        if (backup.getVersion() != CURRENT_VERSION) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份版本不受支持: " + backup.getVersion());
        }
        if (backup.getEntries() == null) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份条目不能为 null");
        }
        for (Entry entry : backup.getEntries()) {
            if (entry == null) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份条目不能为 null");
            }
            JQuickStoreKeys.validate(entry.getNamespace(), "备份命名空间");
            JQuickStoreKeys.validate(entry.getKey(), "备份文档键");
            if (entry.getContent() == null) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份文档内容不能为 null");
            }
        }
    }

    /**
     * 创建备份条目
     */
    public static Entry entry(String namespace, String key, Map<String, Object> content) {
        Entry entry = new Entry();
        entry.setNamespace(namespace);
        entry.setKey(key);
        entry.setContent(content);
        return entry;
    }

    /**
     * 设置备份条目
     */
    public void setEntries(List<Entry> entries) {
        this.entries = entries == null ? new ArrayList<Entry>() : new ArrayList<Entry>(entries);
    }

    /**
     * 单条备份记录。
     */
    @Data
    public static final class Entry {

        private String namespace;

        private String key;

        private Map<String, Object> content = new LinkedHashMap<String, Object>();

        public Entry() {
        }

    }
}
