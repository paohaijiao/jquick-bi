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
 * 渲染产物。字节内容通过副本交付，避免外部修改影响渲染结果。
 *
 * <p>线程安全：实例构造完成后只读。</p>
 */
public class JQuickRenderResult {

    private String format;

    private String contentType;

    private String fileName;

    private byte[] content;

    private int width;

    private int height;

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickRenderResult() {
    }

    /**
     * 构造渲染产物。
     *
     * @param format      格式标识
     * @param contentType MIME 类型
     * @param fileName    文件名
     * @param content     产物字节
     * @param width       像素宽度
     * @param height      像素高度
     * @throws JQuickBIException 字节内容为空
     */
    public JQuickRenderResult(String format, String contentType, String fileName, byte[] content, int width, int height) {
        setFormat(format);
        this.contentType = contentType;
        this.fileName = fileName;
        setContent(content);
        this.width = width;
        this.height = height;
    }

    /**
     * 返回格式标识。
     *
     * @return 格式标识
     */
    public String getFormat() {
        return format;
    }

    /**
     * 设置格式标识。
     *
     * @param format 格式标识，不可为空
     */
    public void setFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "渲染格式不能为空");
        }
        this.format = format;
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
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "渲染产物内容不能为 null");
        }
        this.content = content.clone();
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
