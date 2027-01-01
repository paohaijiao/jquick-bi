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
package io.github.paohaijiao.bi.designer.client;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * 客户端资源入口。本模块只产出脚本文本与资源清单，不启动 HTTP 服务。
 */
public final class JQuickBIDesignerResources {

    /**
     * 脚本静态路径。
     */
    public static final String SCRIPT_PATH = "/io/github/paohaijiao/bi/designer/client/jquick-designer.js";

    private static final String CONTENT_TYPE = "application/javascript; charset=UTF-8";

    private static final String FALLBACK = "form-post";

    private JQuickBIDesignerResources() {
    }

    /**
     * 返回脚本文本
     */
    public static String script() {
        return scriptResource().getContent();
    }

    /**
     * 返回脚本资源描述
     */
    public static JQuickBIDesignerResource scriptResource() {
        InputStream stream = JQuickBIDesignerResources.class.getResourceAsStream(SCRIPT_PATH);
        if (stream == null) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "设计器脚本资源不存在: " + SCRIPT_PATH);
        }
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        } catch (IOException failure) {
            throw JQuickBIException.of(JQuickErrorCode.CONFIG_LOAD_FAILED, "设计器脚本读取失败", failure);
        }
        return new JQuickBIDesignerResource(SCRIPT_PATH, CONTENT_TYPE, content.toString(), FALLBACK);
    }

    /**
     * 返回静态资源清单
     */
    public static List<JQuickBIDesignerResource> manifest() {
        return Collections.singletonList(scriptResource());
    }
}
