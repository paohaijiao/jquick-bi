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
package io.github.paohaijiao.bi.ast.serialize;

import io.github.paohaijiao.bi.ast.license.JQuickBIAstAttributeIsolation;
import io.github.paohaijiao.bi.ast.license.JQuickBIAstElementIsolation;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import lombok.Data;

/**
 * 序列化配置。实例构造完成后只读。
 */
@Data
public final class JQuickBIAstSerializerConfig {

    private static final JQuickBIAstSerializerConfig DEFAULT = new JQuickBIAstSerializerConfig.Builder().build();

    private final JQuickBIAstHtmlMode mode;

    private final boolean pretty;

    private final String indent;

    private final JQuickBIAstElementIsolation elementIsolation;

    private final JQuickBIAstAttributeIsolation attributeIsolation;

    private final String placeholder;

    private JQuickBIAstSerializerConfig(Builder builder) {
        this.mode = builder.mode;
        this.pretty = builder.pretty;
        this.indent = builder.indent;
        this.elementIsolation = builder.elementIsolation;
        this.attributeIsolation = builder.attributeIsolation;
        this.placeholder = builder.placeholder;
    }

    /**
     * 返回默认配置：HTML5、紧凑模式、元素降级或跳过、属性丢弃
     */
    public static JQuickBIAstSerializerConfig defaultConfig() {
        return DEFAULT;
    }

    /**
     * 创建构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 序列化配置构建器
     */
    public static final class Builder {

        private JQuickBIAstHtmlMode mode = JQuickBIAstHtmlMode.HTML5;

        private boolean pretty;

        private String indent = "  ";

        private JQuickBIAstElementIsolation elementIsolation = JQuickBIAstElementIsolation.FALLBACK;

        private JQuickBIAstAttributeIsolation attributeIsolation = JQuickBIAstAttributeIsolation.DROP;

        private String placeholder = "功能不可用";

        private Builder() {
        }

        /**
         * 设置输出模式
         */
        public Builder mode(JQuickBIAstHtmlMode mode) {
            if (mode == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "HTML 输出模式不能为 null");
            }
            this.mode = mode;
            return this;
        }

        /**
         * 设置是否格式化输出
         */
        public Builder pretty(boolean pretty) {
            this.pretty = pretty;
            return this;
        }

        /**
         * 设置缩进文本
         */
        public Builder indent(String indent) {
            if (indent == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "缩进文本不能为 null");
            }
            this.indent = indent;
            return this;
        }

        /**
         * 设置元素隔离方式
         */
        public Builder elementIsolation(JQuickBIAstElementIsolation elementIsolation) {
            if (elementIsolation == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "元素隔离方式不能为 null");
            }
            this.elementIsolation = elementIsolation;
            return this;
        }

        /**
         * 设置属性隔离方式
         */
        public Builder attributeIsolation(JQuickBIAstAttributeIsolation attributeIsolation) {
            if (attributeIsolation == null) {
                throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "属性隔离方式不能为 null");
            }
            this.attributeIsolation = attributeIsolation;
            return this;
        }

        /**
         * 设置占位提示文本
         */
        public Builder placeholder(String placeholder) {
            this.placeholder = placeholder == null ? "" : placeholder;
            return this;
        }

        /**
         * 构建配置
         */
        public JQuickBIAstSerializerConfig build() {
            return new JQuickBIAstSerializerConfig(this);
        }
    }
}
