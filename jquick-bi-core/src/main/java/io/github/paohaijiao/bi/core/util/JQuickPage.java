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
package io.github.paohaijiao.bi.core.util;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 统一分页对象。页码从 1 开始，总页数为只读计算值。
 *
 * <p>线程安全：记录清单返回不可变视图。</p>
 *
 * @param <T> 记录类型
 */
public class JQuickPage<T> {

    private int pageNo;

    private int pageSize;

    private long total;

    private List<T> records = new ArrayList<T>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickPage() {
    }

    /**
     * 构造分页结果。
     *
     * @param pageNo   页码，从 1 开始
     * @param pageSize 每页条数，需大于 0
     * @param total    总记录数，不可为负
     * @param records  当前页记录，不可为 null
     * @throws JQuickBIException 参数非法
     */
    public JQuickPage(int pageNo, int pageSize, long total, List<T> records) {
        setPageNo(pageNo);
        setPageSize(pageSize);
        setTotal(total);
        setRecords(records);
    }

    /**
     * 构造空分页结果。
     *
     * @param pageNo   页码
     * @param pageSize 每页条数
     * @param <T>      记录类型
     * @return 空分页结果
     */
    public static <T> JQuickPage<T> empty(int pageNo, int pageSize) {
        return new JQuickPage<T>(pageNo, pageSize, 0L, Collections.<T>emptyList());
    }

    /**
     * 返回页码。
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
     * 返回总记录数。
     *
     * @return 总记录数
     */
    public long getTotal() {
        return total;
    }

    /**
     * 设置总记录数。
     *
     * @param total 总记录数，不可为负
     */
    public void setTotal(long total) {
        if (total < 0) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "总记录数不能为负数: " + total);
        }
        this.total = total;
    }

    /**
     * 返回当前页记录的不可变视图。
     *
     * @return 当前页记录
     */
    public List<T> getRecords() {
        return Collections.unmodifiableList(records);
    }

    /**
     * 设置当前页记录。
     *
     * @param records 记录清单，不可为 null
     */
    public void setRecords(List<T> records) {
        if (records == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "分页记录不能为 null");
        }
        this.records = new ArrayList<T>(records);
    }

    /**
     * 返回总页数。
     *
     * @return 总页数，无记录时返回 0
     */
    public int getTotalPages() {
        if (total == 0) {
            return 0;
        }
        return (int) ((total + pageSize - 1) / pageSize);
    }

    /**
     * 判断当前页是否没有记录。
     *
     * @return 无记录返回 true
     */
    public boolean isEmpty() {
        return records.isEmpty();
    }
}
