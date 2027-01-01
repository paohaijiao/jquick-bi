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
package io.github.paohaijiao.bi.semantic.document;

import io.github.paohaijiao.bi.core.semantic.JQuickCalculation;
import io.github.paohaijiao.bi.semantic.model.JQuickBICalculation;
import io.github.paohaijiao.bi.semantic.model.JQuickBISemanticExpression;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 计算字段的持久化表示。
 */
@Data
public class JQuickBICalculationDocument {

    private String name;

    private String expressionSource;

    private List<String> dependencies = new ArrayList<String>();

    public static JQuickBICalculationDocument fromCalculation(JQuickCalculation calculation) {
        JQuickBICalculationDocument document = new JQuickBICalculationDocument();
        document.name = calculation.getName();
        document.expressionSource = calculation.getExpression() == null ? null : calculation.getExpression().getSource();
        document.dependencies = new ArrayList<String>(calculation.getDependencies());
        return document;
    }

    public JQuickBICalculation toCalculation() {
        return new JQuickBICalculation(name, new JQuickBISemanticExpression(expressionSource), dependencies);
    }

    public void setDependencies(List<String> dependencies) {
        this.dependencies = dependencies == null? new ArrayList<String>() : new ArrayList<String>(dependencies);
    }
}
