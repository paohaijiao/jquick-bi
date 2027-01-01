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
package io.github.paohaijiao.bi.ast.support;

import io.github.paohaijiao.bi.core.ops.JQuickAuditRecord;
import io.github.paohaijiao.bi.core.spi.infra.JQuickAuditSink;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 测试审计通道。
 */
public class JQuickBIAstTestAuditSink implements JQuickAuditSink {

    private static final List<JQuickAuditRecord> RECORDS = new ArrayList<JQuickAuditRecord>();

    /**
     * 返回审计记录。
     *
     * @return 审计记录清单
     */
    public static synchronized List<JQuickAuditRecord> records() {
        return Collections.unmodifiableList(new ArrayList<JQuickAuditRecord>(RECORDS));
    }

    /**
     * 清空审计记录。
     */
    public static synchronized void reset() {
        RECORDS.clear();
    }

    @Override
    public String getId() {
        return "jquick-bi-ast-test-audit";
    }

    @Override
    public synchronized void record(JQuickAuditRecord record) {
        RECORDS.add(record);
    }

    @Override
    public synchronized List<JQuickAuditRecord> query(Map<String, Object> criteria) {
        return Collections.unmodifiableList(new ArrayList<JQuickAuditRecord>(RECORDS));
    }
}
