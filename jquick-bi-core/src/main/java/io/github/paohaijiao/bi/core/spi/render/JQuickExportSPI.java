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

import java.util.List;

/**
 * 导出 SPI。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickExportSPI {

    /**
     * 返回导出实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 返回支持的格式清单。
     *
     * @return 格式标识清单
     */
    List<String> getSupportedFormats();

    /**
     * 执行导出。
     *
     * @param request 导出请求，不可为 null
     * @return 导出产物
     * @throws JQuickBIException 请求为空、格式不支持或导出失败
     */
    JQuickExportResult export(JQuickExportRequest request);
}
