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
package io.github.paohaijiao.bi.core.license.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 钩子拦截记录的测试收集点。
 */
public final class JQuickHookRecords {

    private static final List<String> RECORDS = Collections.synchronizedList(new ArrayList<String>());

    private JQuickHookRecords() {
    }

    /**
     * 追加一条拦截记录。
     *
     * @param record 记录内容
     */
    public static void add(String record) {
        RECORDS.add(record);
    }

    /**
     * 返回记录副本。
     *
     * @return 记录清单
     */
    public static List<String> snapshot() {
        synchronized (RECORDS) {
            return new ArrayList<String>(RECORDS);
        }
    }

    /**
     * 清空记录。
     */
    public static void clear() {
        RECORDS.clear();
    }
}
