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
package io.github.paohaijiao.bi.ast.factory;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.ast.node.JQuickBIAstHtmlDocument;
import io.github.paohaijiao.bi.core.render.JQuickHtmlDocument;
import io.github.paohaijiao.bi.core.spi.element.JQuickHtmlDocumentFactory;

/**
 * 页面文档工厂，供服务端装配整页。
 */
@Priority(50)
public class JQuickBIAstDocumentFactory implements JQuickHtmlDocumentFactory {

    @Override
    public String getId() {
        return "jquick-bi-ast";
    }

    @Override
    public JQuickHtmlDocument create() {
        return new JQuickBIAstHtmlDocument();
    }
}
