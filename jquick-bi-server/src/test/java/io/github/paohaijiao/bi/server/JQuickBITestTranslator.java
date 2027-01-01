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
package io.github.paohaijiao.bi.server;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.canvas.JQuickCanvasElement;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;
import io.github.paohaijiao.bi.core.model.JQuickBIDataSet;
import io.github.paohaijiao.bi.core.render.JQuickHtmlNode;
import io.github.paohaijiao.bi.core.spi.element.JQuickComponentTranslator;

/**
 * 测试中经 SPI 注册的元素翻译器。
 */
@Priority(1)
public class JQuickBITestTranslator implements JQuickComponentTranslator {

    public static volatile int CALLS;

    /** 仅在 server 单元测试中启用，避免覆盖端到端渲染链路。 */
    public static volatile boolean ENABLED;

    @Override
    public String getId() {
        return "test-translator";
    }

    @Override
    public boolean supports(JQuickCanvasElement element) {
        return ENABLED && element != null;
    }

    @Override
    public JQuickHtmlNode translate(JQuickCanvasElement element,
                                    JQuickBIDataSet dataSet,
                                    JQuickBIContext context) {
        CALLS++;
        String id = element.getId();
        return new JQuickHtmlNode() {
            @Override
            public String getNodeName() {
                return "span";
            }

            @Override
            public void render(StringBuilder out) {
                out.append("<span data-element=\"").append(id)
                        .append("\">").append(id).append("</span>");
            }

            @Override
            public String toString() {
                StringBuilder out = new StringBuilder();
                render(out);
                return out.toString();
            }
        };
    }
}
