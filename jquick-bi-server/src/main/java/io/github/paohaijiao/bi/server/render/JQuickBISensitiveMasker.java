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
package io.github.paohaijiao.bi.server.render;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 页面输出前的敏感字段脱敏。按配置开关处理手机号与证件号。
 */
public class JQuickBISensitiveMasker {

    private static final Pattern MOBILE = Pattern.compile("(?<![0-9])1[3-9][0-9]{9}(?![0-9])");

    private static final Pattern ID_CARD = Pattern.compile("(?<![0-9])[0-9]{17}[0-9Xx](?![0-9])");

    private final boolean enabled;

    public JQuickBISensitiveMasker(boolean enabled) {
        this.enabled = enabled;
    }

    private static String maskMobile(String text) {
        Matcher matcher = MOBILE.matcher(text);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) {
            String value = matcher.group();
            matcher.appendReplacement(out, value.substring(0, 3) + "****" + value.substring(value.length() - 4));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static String maskIdCard(String text) {
        Matcher matcher = ID_CARD.matcher(text);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) {
            String value = matcher.group();
            matcher.appendReplacement(out, value.substring(0, 4) + "**********" + value.substring(value.length() - 4));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    /**
     * 对文本执行脱敏。
     */
    public String mask(String text) {
        if (!enabled || text == null || text.isEmpty()) {
            return text;
        }
        return maskIdCard(maskMobile(text));
    }
}
