/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
package io.github.paohaijiao.bi.query.plan;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickQueryRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 逻辑查询注册中心。按数据集定义标识保存计划，供查询执行器查找。
 */
public class JQuickBIQueryPlanRegistry {

    private final ConcurrentMap<String, JQuickBILogicalQuery> plans = new ConcurrentHashMap<String, JQuickBILogicalQuery>();

    public void register(JQuickBILogicalQuery plan) {
        if (plan == null || plan.getDataSetDefinitionId() == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询计划及数据集标识不能为空");
        }
        plans.put(plan.getDataSetDefinitionId(), plan);
    }

    public JQuickBILogicalQuery find(JQuickQueryRequest request) {
        if (request == null) {
            return null;
        }
        if (request.getId() != null) {
            JQuickBILogicalQuery byRequest = plans.get(request.getId());
            if (byRequest != null) {
                return byRequest;
            }
        }
        return plans.get(request.getDataSetDefinitionId());
    }

    public JQuickBILogicalQuery get(String key) {
        return plans.get(key);
    }

    public void remove(String key) {
        plans.remove(key);
    }

    public List<JQuickBILogicalQuery> all() {
        return Collections.unmodifiableList(new ArrayList<JQuickBILogicalQuery>(plans.values()));
    }
}
