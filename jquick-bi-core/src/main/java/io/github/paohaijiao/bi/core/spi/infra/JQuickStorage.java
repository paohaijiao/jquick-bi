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
package io.github.paohaijiao.bi.core.spi.infra;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;

import java.util.List;
import java.util.Map;

/**
 * 持久化 SPI。
 *
 * <p>线程安全：实现需无状态或线程安全，供服务端并发调用。</p>
 */
public interface JQuickStorage {

    /**
     * 返回存储后端类型标识，供配置条件过滤。
     *
     * @return 后端类型标识
     */
    String getBackendType();

    /**
     * 保存文档。已存在时按实现的版本策略覆盖。
     *
     * @param namespace 命名空间，不可为空
     * @param key       文档键，不可为空
     * @param document  文档内容，不可为 null
     * @throws JQuickBIException 参数非法或写入失败
     */
    void save(String namespace, String key, Map<String, Object> document);

    /**
     * 加载文档。
     *
     * @param namespace 命名空间
     * @param key       文档键
     * @return 文档内容，不存在返回 null
     * @throws JQuickBIException 读取失败
     */
    Map<String, Object> load(String namespace, String key);

    /**
     * 删除文档。文档不存在时静默返回。
     *
     * @param namespace 命名空间
     * @param key       文档键
     * @throws JQuickBIException 删除失败
     */
    void delete(String namespace, String key);

    /**
     * 判断文档是否存在。
     *
     * @param namespace 命名空间
     * @param key       文档键
     * @return 存在返回 true
     */
    boolean exists(String namespace, String key);

    /**
     * 列出命名空间下的文档键。
     *
     * @param namespace 命名空间
     * @return 文档键清单
     */
    List<String> list(String namespace);

    /**
     * 导出全量备份。
     *
     * @return 备份内容
     * @throws JQuickBIException 备份失败
     */
    String backup();

    /**
     * 从备份恢复。恢复失败时实现需保证上一版数据可继续读取。
     *
     * @param backup 备份内容，不可为空
     * @throws JQuickBIException 备份内容非法或恢复失败
     */
    void restore(String backup);
}
