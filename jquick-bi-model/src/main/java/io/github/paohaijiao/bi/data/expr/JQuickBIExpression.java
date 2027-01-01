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
package io.github.paohaijiao.bi.data.expr;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.expr.JQuickExpression;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 数据绑定使用的表达式。仅保存源文本与引用关系，解析与求值由表达式引擎完成。
 */
@Data
public class JQuickBIExpression implements JQuickExpression {

    private static final Pattern REFERENCE = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_.]*)\\}");

    private String source = "";

    public JQuickBIExpression() {
    }

    public JQuickBIExpression(String source) {
        setSource(source);
    }

    @Override
    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "表达式源文本不能为空");
        }
        this.source = source;
    }

    /**
     * 返回表达式中以 ${name} 形式声明的引用名称。
     *
     * @return 引用名称清单，只读
     */
    public List<String> getReferences() {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> references = new ArrayList<String>();
        Matcher matcher = REFERENCE.matcher(source);
        while (matcher.find()) {
            String value = matcher.group(1);
            if (!references.contains(value)) {
                references.add(value);
            }
        }
        return Collections.unmodifiableList(references);
    }

    @Override
    public String toString() {
        return source;
    }
}
