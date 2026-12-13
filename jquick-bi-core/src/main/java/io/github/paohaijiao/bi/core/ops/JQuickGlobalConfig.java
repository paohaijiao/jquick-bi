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
package io.github.paohaijiao.bi.core.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局配置模型。按 server / datasource / storage / license / i18n / schedule / audit 分区装配各模块实现。
 *
 * <p>线程安全：分区映射返回不可修改视图；配置变更由服务端在启动阶段完成。</p>
 */
public class JQuickGlobalConfig {

    /**
     * 服务配置分区名称。
     */
    public static final String SECTION_SERVER = "server";

    /**
     * 数据源配置分区名称。
     */
    public static final String SECTION_DATASOURCE = "datasource";

    /**
     * 存储配置分区名称。
     */
    public static final String SECTION_STORAGE = "storage";

    /**
     * 授权配置分区名称。
     */
    public static final String SECTION_LICENSE = "license";

    /**
     * 国际化配置分区名称。
     */
    public static final String SECTION_I18N = "i18n";

    /**
     * 调度配置分区名称。
     */
    public static final String SECTION_SCHEDULE = "schedule";

    /**
     * 审计配置分区名称。
     */
    public static final String SECTION_AUDIT = "audit";

    private Map<String, Map<String, Object>> sections = new LinkedHashMap<String, Map<String, Object>>();

    /**
     * 构造空配置。
     */
    public JQuickGlobalConfig() {
    }

    /**
     * 返回全部分区的不可修改视图。
     *
     * @return 分区映射
     */
    public Map<String, Map<String, Object>> getSections() {
        Map<String, Map<String, Object>> safe = new LinkedHashMap<String, Map<String, Object>>();
        for (Map.Entry<String, Map<String, Object>> entry : sections.entrySet()) {
            safe.put(entry.getKey(), Collections.unmodifiableMap(entry.getValue()));
        }
        return Collections.unmodifiableMap(safe);
    }

    /**
     * 设置全部分区。
     *
     * @param sections 分区映射，不可为 null
     */
    public void setSections(Map<String, Map<String, Object>> sections) {
        if (sections == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "配置分区不能为 null");
        }
        this.sections = new LinkedHashMap<String, Map<String, Object>>();
        for (Map.Entry<String, Map<String, Object>> entry : sections.entrySet()) {
            setSection(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 返回指定分区的不可修改视图。
     *
     * @param name 分区名称，不可为空
     * @return 分区配置，不存在返回空映射
     */
    public Map<String, Object> getSection(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "配置分区名称不能为空");
        }
        Map<String, Object> section = sections.get(name);
        return section == null ? Collections.<String, Object>emptyMap() : Collections.unmodifiableMap(section);
    }

    /**
     * 设置指定分区。
     *
     * @param name   分区名称，不可为空
     * @param values 分区配置，不可为 null
     */
    public void setSection(String name, Map<String, Object> values) {
        if (name == null || name.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "配置分区名称不能为空");
        }
        if (values == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "分区配置不能为 null");
        }
        sections.put(name, new LinkedHashMap<String, Object>(values));
    }

    /**
     * 返回分区中的单个配置项。
     *
     * @param section 分区名称
     * @param key     配置项名称
     * @return 配置项值，不存在返回 null
     */
    public Object get(String section, String key) {
        return getSection(section).get(key);
    }

    /**
     * 设置分区中的单个配置项。
     *
     * @param section 分区名称
     * @param key     配置项名称，不可为空
     * @param value   配置项值
     */
    public void put(String section, String key, Object value) {
        if (key == null || key.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "配置项名称不能为空");
        }
        if (!sections.containsKey(section)) {
            sections.put(section, new LinkedHashMap<String, Object>());
        }
        sections.get(section).put(key, value);
    }

    /**
     * 判断是否存在指定分区。
     *
     * @param section 分区名称
     * @return 存在返回 true
     */
    public boolean hasSection(String section) {
        return sections.containsKey(section);
    }
}
