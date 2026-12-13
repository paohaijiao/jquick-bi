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
package io.github.paohaijiao.bi.core.query;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.*;

/**
 * 查询请求。
 *
 * <p>线程安全：集合字段返回不可变视图。</p>
 */
public class JQuickQueryRequest {

    private String id;

    private String dataSetDefinitionId;

    private List<String> dimensions = new ArrayList<String>();

    private List<String> metrics = new ArrayList<String>();

    private List<JQuickQueryFilter> filters = new ArrayList<JQuickQueryFilter>();

    private List<JQuickQuerySort> sorts = new ArrayList<JQuickQuerySort>();

    private int pageNo = 1;

    private int pageSize = 1000;

    private long timeoutMillis = 30000L;

    private Map<String, Object> variables = new LinkedHashMap<String, Object>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickQueryRequest() {
    }

    /**
     * 创建查询请求构建器。
     *
     * @return 构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 返回请求标识。
     *
     * @return 请求标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置请求标识。
     *
     * @param id 请求标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 返回数据集定义标识。
     *
     * @return 数据集定义标识
     */
    public String getDataSetDefinitionId() {
        return dataSetDefinitionId;
    }

    /**
     * 设置数据集定义标识。
     *
     * @param dataSetDefinitionId 数据集定义标识，不可为空
     */
    public void setDataSetDefinitionId(String dataSetDefinitionId) {
        if (dataSetDefinitionId == null || dataSetDefinitionId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义标识不能为空");
        }
        this.dataSetDefinitionId = dataSetDefinitionId;
    }

    /**
     * 返回维度名称清单。
     *
     * @return 维度名称不可变清单
     */
    public List<String> getDimensions() {
        return Collections.unmodifiableList(dimensions);
    }

    /**
     * 设置维度名称清单。
     *
     * @param dimensions 维度名称清单，不可为 null
     */
    public void setDimensions(List<String> dimensions) {
        if (dimensions == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "维度清单不能为 null");
        }
        this.dimensions = new ArrayList<String>(dimensions);
    }

    /**
     * 返回度量名称清单。
     *
     * @return 度量名称不可变清单
     */
    public List<String> getMetrics() {
        return Collections.unmodifiableList(metrics);
    }

    /**
     * 设置度量名称清单。
     *
     * @param metrics 度量名称清单，不可为 null
     */
    public void setMetrics(List<String> metrics) {
        if (metrics == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "度量清单不能为 null");
        }
        this.metrics = new ArrayList<String>(metrics);
    }

    /**
     * 返回筛选条件清单。
     *
     * @return 筛选条件不可变清单
     */
    public List<JQuickQueryFilter> getFilters() {
        return Collections.unmodifiableList(filters);
    }

    /**
     * 设置筛选条件清单。
     *
     * @param filters 筛选条件清单，不可为 null
     */
    public void setFilters(List<JQuickQueryFilter> filters) {
        if (filters == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "筛选条件清单不能为 null");
        }
        this.filters = new ArrayList<JQuickQueryFilter>(filters);
    }

    /**
     * 返回排序条件清单。
     *
     * @return 排序条件不可变清单
     */
    public List<JQuickQuerySort> getSorts() {
        return Collections.unmodifiableList(sorts);
    }

    /**
     * 设置排序条件清单。
     *
     * @param sorts 排序条件清单，不可为 null
     */
    public void setSorts(List<JQuickQuerySort> sorts) {
        if (sorts == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "排序条件清单不能为 null");
        }
        this.sorts = new ArrayList<JQuickQuerySort>(sorts);
    }

    /**
     * 返回页码，从 1 开始。
     *
     * @return 页码
     */
    public int getPageNo() {
        return pageNo;
    }

    /**
     * 设置页码。
     *
     * @param pageNo 页码，从 1 开始
     */
    public void setPageNo(int pageNo) {
        if (pageNo < 1) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "页码必须从 1 开始: " + pageNo);
        }
        this.pageNo = pageNo;
    }

    /**
     * 返回每页条数。
     *
     * @return 每页条数
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * 设置每页条数。
     *
     * @param pageSize 每页条数，需大于 0
     */
    public void setPageSize(int pageSize) {
        if (pageSize < 1) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "每页条数必须大于 0: " + pageSize);
        }
        this.pageSize = pageSize;
    }

    /**
     * 返回查询超时预算。
     *
     * @return 超时预算，单位毫秒
     */
    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    /**
     * 设置查询超时预算。
     *
     * @param timeoutMillis 超时预算，需大于 0
     */
    public void setTimeoutMillis(long timeoutMillis) {
        if (timeoutMillis <= 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "查询超时预算必须大于 0");
        }
        this.timeoutMillis = timeoutMillis;
    }

    /**
     * 返回查询变量映射。
     *
     * @return 变量映射不可修改视图
     */
    public Map<String, Object> getVariables() {
        return Collections.unmodifiableMap(variables);
    }

    /**
     * 设置查询变量映射。
     *
     * @param variables 查询变量映射，不可为 null
     */
    public void setVariables(Map<String, Object> variables) {
        if (variables == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "查询变量不能为 null");
        }
        this.variables = new LinkedHashMap<String, Object>(variables);
    }

    /**
     * 查询请求构建器。
     */
    public static final class Builder {

        private final JQuickQueryRequest request = new JQuickQueryRequest();

        private Builder() {
        }

        /**
         * 设置请求标识。
         *
         * @param id 请求标识
         * @return 构建器
         */
        public Builder id(String id) {
            request.id = id;
            return this;
        }

        /**
         * 设置数据集定义标识。
         *
         * @param dataSetDefinitionId 数据集定义标识
         * @return 构建器
         */
        public Builder dataSetDefinitionId(String dataSetDefinitionId) {
            request.setDataSetDefinitionId(dataSetDefinitionId);
            return this;
        }

        /**
         * 添加维度。
         *
         * @param dimension 维度名称
         * @return 构建器
         */
        public Builder dimension(String dimension) {
            request.dimensions.add(dimension);
            return this;
        }

        /**
         * 添加度量。
         *
         * @param metric 度量名称
         * @return 构建器
         */
        public Builder metric(String metric) {
            request.metrics.add(metric);
            return this;
        }

        /**
         * 添加筛选条件。
         *
         * @param filter 筛选条件
         * @return 构建器
         */
        public Builder filter(JQuickQueryFilter filter) {
            request.filters.add(filter);
            return this;
        }

        /**
         * 添加排序条件。
         *
         * @param sort 排序条件
         * @return 构建器
         */
        public Builder sort(JQuickQuerySort sort) {
            request.sorts.add(sort);
            return this;
        }

        /**
         * 设置分页参数。
         *
         * @param pageNo   页码
         * @param pageSize 每页条数
         * @return 构建器
         */
        public Builder page(int pageNo, int pageSize) {
            request.setPageNo(pageNo);
            request.setPageSize(pageSize);
            return this;
        }

        /**
         * 设置超时预算。
         *
         * @param timeoutMillis 超时预算
         * @return 构建器
         */
        public Builder timeoutMillis(long timeoutMillis) {
            request.setTimeoutMillis(timeoutMillis);
            return this;
        }

        /**
         * 构建查询请求。
         *
         * @return 查询请求
         */
        public JQuickQueryRequest build() {
            if (request.dataSetDefinitionId == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "数据集定义标识不能为空");
            }
            return request;
        }
    }
}
