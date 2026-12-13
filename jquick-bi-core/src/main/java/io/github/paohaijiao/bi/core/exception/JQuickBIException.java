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
package io.github.paohaijiao.bi.core.exception;

/**
 * 业务异常基类。异常信息始终携带业务错误码与可定位的上下文描述。
 *
 * <p>线程安全：异常对象构造完成后字段不再变更；异常本身不持有共享可变状态。</p>
 */
public class JQuickBIException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final JQuickErrorCode errorCode;

    private final String detail;

    /**
     * 按错误码构造异常，使用错误码自带的诊断描述。
     *
     * @param errorCode 业务错误码，不可为 null
     */
    public JQuickBIException(JQuickErrorCode errorCode) {
        this(errorCode, null, null);
    }

    /**
     * 按错误码与上下文描述构造异常。
     *
     * @param errorCode 业务错误码，不可为 null
     * @param detail    可定位的上下文描述，允许为 null
     */
    public JQuickBIException(JQuickErrorCode errorCode, String detail) {
        this(errorCode, detail, null);
    }

    /**
     * 按错误码、上下文描述与根因构造异常。
     *
     * @param errorCode 业务错误码，不可为 null
     * @param detail    可定位的上下文描述，允许为 null
     * @param cause     根因，允许为 null
     */
    public JQuickBIException(JQuickErrorCode errorCode, String detail, Throwable cause) {
        super(buildMessage(errorCode, detail), cause);
        if (errorCode == null) {
            throw new IllegalArgumentException("业务错误码不能为 null");
        }
        this.errorCode = errorCode;
        this.detail = detail;
    }

    private static String buildMessage(JQuickErrorCode errorCode, String detail) {
        if (errorCode == null) {
            return "BI-UNKNOWN 业务错误码缺失";
        }
        String base = errorCode.getCode() + " " + errorCode.getDefaultMessage();
        return detail == null || detail.trim().isEmpty() ? base : base + ": " + detail;
    }

    /**
     * 构造业务异常的工厂方法。
     *
     * @param errorCode 业务错误码
     * @param detail    上下文描述
     * @return 业务异常实例
     */
    public static JQuickBIException of(JQuickErrorCode errorCode, String detail) {
        return new JQuickBIException(errorCode, detail);
    }

    /**
     * 构造带根因的业务异常。
     *
     * @param errorCode 业务错误码
     * @param detail    上下文描述
     * @param cause     根因
     * @return 业务异常实例
     */
    public static JQuickBIException of(JQuickErrorCode errorCode, String detail, Throwable cause) {
        return new JQuickBIException(errorCode, detail, cause);
    }

    /**
     * 返回业务错误码枚举。
     *
     * @return 业务错误码
     */
    public JQuickErrorCode getErrorCode() {
        return errorCode;
    }

    /**
     * 返回机器可读的错误码字符串。
     *
     * @return 错误码字符串
     */
    public String getCode() {
        return errorCode.getCode();
    }

    /**
     * 返回构造时传入的上下文描述。
     *
     * @return 上下文描述，可能为 null
     */
    public String getDetail() {
        return detail;
    }
}
