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
package io.github.paohaijiao.bi.core.spi;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

/**
 * 导出产物元信息。字节内容通过副本交付。
 *
 * <p>线程安全：实例构造完成后只读。</p>
 */
public class JQuickExportResult {

    private String format;

    private String fileName;

    private String contentType;

    private byte[] content;


    private long size;

    private int width;

    private int height;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickExportResult() {
    }

    /**
     * 返回导出格式。
     *
     * @return 格式标识
     */
    public String getFormat() {
        return format;
    }

    /**
     * 设置导出格式。
     *
     * @param format 格式标识，不可为空
     */
    public void setFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "导出格式不能为空");
        }
        this.format = format;
    }

    /**
     * 返回文件名。
     *
     * @return 文件名
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * 设置文件名。
     *
     * @param fileName 文件名
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * 返回 MIME 类型。
     *
     * @return MIME 类型
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * 设置 MIME 类型。
     *
     * @param contentType MIME 类型
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * 返回产物字节的副本。
     *
     * @return 产物字节
     */
    public byte[] getContent() {
        return content == null ? null : content.clone();
    }

    /**
     * 设置产物字节。
     *
     * @param content 产物字节，不可为 null
     */
    public void setContent(byte[] content) {
        if (content == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "导出产物内容不能为 null");
        }
        this.content = content.clone();
        this.size = content.length;
    }

    /**
     * 返回产物字节数。
     *
     * @return 字节数
     */
    public long getSize() {
        return size;
    }

    /**
     * 设置产物字节数。
     *
     * @param size 字节数
     */
    public void setSize(long size) {
        this.size = size;
    }

    /**
     * 返回像素宽度。
     *
     * @return 像素宽度
     */
    public int getWidth() {
        return width;
    }

    /**
     * 设置像素宽度。
     *
     * @param width 像素宽度
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * 返回像素高度。
     *
     * @return 像素高度
     */
    public int getHeight() {
        return height;
    }

    /**
     * 设置像素高度。
     *
     * @param height 像素高度
     */
    public void setHeight(int height) {
        this.height = height;
    }
}
