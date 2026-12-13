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
 * 业务错误码。错误码与展示文案分离，展示文案由调用方按语言环境解析。
 *
 * <p>线程安全：枚举常量不可变，可安全共享。</p>
 */
public enum JQuickErrorCode {

    PARAM_INVALID("BI-PARAM-001", "参数不合法"),
    PARAM_REQUIRED("BI-PARAM-002", "缺少必填参数"),

    CANVAS_NOT_FOUND("BI-CANVAS-001", "画布不存在"),
    CANVAS_VERSION_CONFLICT("BI-CANVAS-002", "画布版本冲突"),
    CANVAS_ELEMENT_DUPLICATE("BI-CANVAS-003", "画布元素标识重复"),
    CANVAS_NESTING_CYCLE("BI-CANVAS-004", "画布元素嵌套成环"),

    SEMANTIC_FIELD_MISSING("BI-SEMANTIC-001", "语义字段不存在"),
    SEMANTIC_CYCLE("BI-SEMANTIC-002", "语义字段循环依赖"),
    SEMANTIC_CONFLICT("BI-SEMANTIC-003", "语义字段命名冲突"),

    QUERY_EXECUTION_FAILED("BI-QUERY-001", "查询执行失败"),
    QUERY_TIMEOUT("BI-QUERY-002", "查询执行超时"),
    QUERY_RESULT_MISMATCH("BI-QUERY-003", "查询结果与列定义不一致"),
    QUERY_PERMISSION_DENIED("BI-QUERY-004", "查询越权被拒绝"),

    CACHE_UNAVAILABLE("BI-CACHE-001", "缓存服务不可用"),

    PERMISSION_DENIED("BI-PERM-001", "数据权限不足"),

    LICENSE_DENIED("BI-LICENSE-001", "功能未授权"),
    LICENSE_HOOK_REJECTED("BI-LICENSE-002", "授权钩子拒绝"),

    RENDER_FAILED("BI-RENDER-001", "渲染失败"),

    EXPORT_FAILED("BI-EXPORT-001", "导出失败"),

    STORAGE_FAILED("BI-STORE-001", "存储操作失败"),
    STORAGE_VERSION_CONFLICT("BI-STORE-002", "存储版本冲突"),

    AUTH_FAILED("BI-AUTH-001", "认证失败"),
    AUTH_TOKEN_EXPIRED("BI-AUTH-002", "会话已过期"),

    HTML_SERIALIZE_FAILED("BI-HTML-001", "HTML 序列化失败"),
    HTML_ATTRIBUTE_REJECTED("BI-HTML-002", "HTML 属性被拒绝"),

    CONFIG_INVALID("BI-CONFIG-001", "配置非法"),
    CONFIG_LOAD_FAILED("BI-CONFIG-002", "配置加载失败"),

    INTERACTION_INVALID("BI-INTERACT-001", "交互请求非法"),
    INTERACTION_REJECTED("BI-INTERACT-002", "交互被拒绝"),

    EDIT_OUT_OF_BOUNDS("BI-EDIT-001", "编辑操作越界"),
    EDIT_CIRCULAR_NEST("BI-EDIT-002", "编辑操作形成循环嵌套"),
    EDIT_VERSION_CONFLICT("BI-EDIT-003", "编辑版本冲突"),
    EDIT_COMMAND_INVALID("BI-EDIT-004", "编辑命令校验失败"),

    SCHEDULE_FAILED("BI-SCHEDULE-001", "调度任务执行失败"),

    I18N_BUNDLE_MISSING("BI-I18N-001", "国际化文案缺失");

    private final String code;
    private final String defaultMessage;

    JQuickErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    /**
     * 按错误码字符串查找枚举常量。
     *
     * @param code 错误码字符串
     * @return 匹配的枚举常量
     * @throws JQuickBIException code 为空或无匹配项
     */
    public static JQuickErrorCode fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "错误码不能为空");
        }
        for (JQuickErrorCode value : values()) {
            if (value.code.equals(code.trim())) {
                return value;
            }
        }
        throw JQuickBIException.of(JQuickErrorCode.PARAM_INVALID, "未知错误码: " + code);
    }

    /**
     * 返回稳定的机器可读错误码。
     *
     * @return 错误码字符串
     */
    public String getCode() {
        return code;
    }

    /**
     * 返回该错误码对应的默认诊断描述。
     *
     * @return 默认诊断描述
     */
    public String getDefaultMessage() {
        return defaultMessage;
    }

    @Override
    public String toString() {
        return code + " " + defaultMessage;
    }
}
