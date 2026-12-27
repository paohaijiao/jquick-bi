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
package io.github.paohaijiao.bi.server.ops;

import com.github.paohaijiao.i18n.I18nUtils;
import com.github.paohaijiao.i18n.Messages;
import io.github.paohaijiao.bi.core.context.JQuickBIContext;

import java.util.Locale;

/**
 * 服务端错误与页面文案本地化。语言来源为请求中的 BI 上下文。
 */
public final class JQuickBILocalizedMessages {

    private JQuickBILocalizedMessages() {
    }

    /**
     * 按上下文语言解析文案，解析失败时返回调用方提供的默认文案。
     */
    public static String message(JQuickBIContext context, String key,
                                 String fallback, Object... arguments) {
        Locale previous = I18nUtils.getCurrentLocale();
        try {
            if (context != null && context.getLocale() != null
                    && !context.getLocale().trim().isEmpty()) {
                I18nUtils.setLocale(Locale.forLanguageTag(
                        context.getLocale().replace('_', '-')));
            }
            String resolved = Messages.getString(
                    JQuickBILocalizedMessages.class.getPackage(), key, arguments);
            if (resolved != null && !resolved.trim().isEmpty()
                    && !resolved.equals(key)) {
                return resolved;
            }
        } catch (RuntimeException ignored) {
            // 回退到默认文案
        } finally {
            if (previous != null) {
                I18nUtils.setLocale(previous);
            } else {
                I18nUtils.clearThreadLocale();
            }
        }
        return arguments == null || arguments.length == 0
                ? fallback : String.format(Locale.ROOT, fallback, arguments);
    }
}
