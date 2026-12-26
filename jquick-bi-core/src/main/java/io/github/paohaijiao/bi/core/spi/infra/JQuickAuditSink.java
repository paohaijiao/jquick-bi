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

import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;

import java.util.List;
import java.util.Map;

/**
 * 审计落库 SPI。写入失败应降级为告警，不阻断主流程。
 *
 * <p>线程安全：实现需无状态或线程安全。</p>
 */
public interface JQuickAuditSink {

    /**
     * 返回审计实现标识。
     *
     * @return 实现标识
     */
    String getId();

    /**
     * 写入审计记录。
     *
     * @param record 审计记录，不可为 null
     */
    void record(JQuickAuditRecord record);

    /**
     * 按条件查询审计记录。条件支持 principal、action、object、traceId、from、to。
     *
     * @param criteria 查询条件
     * @return 审计记录清单
     */
    List<JQuickAuditRecord> query(Map<String, Object> criteria);
}
