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
package io.github.paohaijiao.bi.core.spi.render;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import lombok.Data;

/**
 * 导出产物元信息。字节内容通过副本交付。
 *
 * <p>线程安全：实例构造完成后只读。</p>
 */
@Data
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

}
