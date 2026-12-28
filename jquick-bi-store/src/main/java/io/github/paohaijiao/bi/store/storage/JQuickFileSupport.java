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

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

/**
 * 本地文件原子写入与目录替换工具。
 */
public final class JQuickFileSupport {

    private JQuickFileSupport() {
    }

    /**
     * 写入文件，先写临时文件再原子替换
     */
    public static void writeAtomic(File target, String content) {
        File parent = target.getAbsoluteFile().getParentFile();
        if (parent == null || (!parent.exists() && !parent.mkdirs())) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "无法创建存储目录: " + parent);
        }
        Path temp = null;
        try {
            temp = Files.createTempFile(parent.toPath(), ".jquick-bi-", ".tmp");
            Files.write(temp, content.getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException fallback) {
                Files.move(temp, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "写入存储文件失败: " + target.getName(), failure);
        } finally {
            deleteQuietly(temp == null ? null : temp.toFile());
        }
    }

    /**
     * 读取 UTF-8 文本
     */
    public static String readText(File file) {
        try {
            return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "读取存储文件失败: " + file.getName(), failure);
        }
    }

    /**
     * 用暂存目录整体替换存储目录。失败时恢复原目录
     */
    public static void replaceDirectory(File target, List<JQuickStoreBackup.Entry> entries, DirectoryWriter writer) {
        File parent = target.getAbsoluteFile().getParentFile();
        if (parent == null || (!parent.exists() && !parent.mkdirs())) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "无法创建存储父目录: " + parent);
        }
        File staging = new File(parent, target.getName() + ".staging-" + UUID.randomUUID());
        File previous = new File(parent, target.getName() + ".backup-" + UUID.randomUUID());
        boolean targetExists = target.exists();
        if (!staging.mkdirs()) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "无法创建暂存目录: " + staging.getName());
        }
        try {
            for (JQuickStoreBackup.Entry entry : entries) {
                writer.write(staging, entry);
            }
            if (targetExists && !target.renameTo(previous)) {
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "备份原存储目录失败");
            }
            if (!staging.renameTo(target)) {
                if (targetExists) {
                    previous.renameTo(target);
                }
                throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED, "替换存储目录失败");
            }
            if (targetExists) {
                deleteRecursively(previous);
            }
        } finally {
            deleteQuietly(staging);
        }
    }

    /**
     * 删除文件，忽略失败
     */
    public static void deleteQuietly(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException ignored) {
            // 清理失败不影响主流程
        }
    }

    /**
     * 递归删除目录，仅限本模块创建的临时目录
     */
    public static void deleteRecursively(File directory) {
        if (directory == null || !directory.exists()) {
            return;
        }
        File[] children = directory.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) {
                    deleteRecursively(child);
                } else {
                    deleteQuietly(child);
                }
            }
        }
        deleteQuietly(directory);
    }

    /**
     * 目录条目写入器。
     */
    public interface DirectoryWriter {

        /**
         * 写入单个备份条目。
         */
        void write(File directory, JQuickStoreBackup.Entry entry);
    }
}
