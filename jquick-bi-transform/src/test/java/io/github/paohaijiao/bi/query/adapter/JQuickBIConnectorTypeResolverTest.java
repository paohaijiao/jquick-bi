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
package io.github.paohaijiao.bi.query.adapter;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.core.query.JQuickDataSourceType;
import io.github.paohaijiao.bi.query.JQuickBITestSupport;
import io.github.paohaijiao.bi.query.spi.JQuickBIConnectorTypeRule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link JQuickBIConnectorTypeResolver} 规则仲裁与扩展性业务测试。
 */
class JQuickBIConnectorTypeResolverTest {

    @AfterEach
    void clearRuntimeRulesAfterEach() {
        JQuickBIConnectorTypeResolver.clearRuntimeRules();
    }

    /**
     * 校验四类内置规则对默认映射的推导：REST 固定 CURL、REDIS 固定 REDIS，
     * 数据库与文件由子类型大写推导。
     *
     * <pre>
     * -- FROM 后的连接器类型由配置推导
     * SELECT field(id) -> id:int FROM CURL(...);          -- REST 数据源
     * SELECT field(id) -> id:int FROM MYSQL(...);         -- DATABASE + MYSQL
     * SELECT field(region) -> region:string FROM CSV(...); -- FILE + CSV
     * </pre>
     */
    @Test
    void builtInRulesResolveAllDefaultConnectorCodes() {
        assertEquals("CURL", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("rest", JQuickDataSourceType.REST, null, false)));
        assertEquals("REDIS", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("redis", JQuickDataSourceType.REDIS, null, false)));
        assertEquals("MYSQL", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("mysql", JQuickDataSourceType.DATABASE, "mysql", false)));
        assertEquals("H2", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("h2", JQuickDataSourceType.DATABASE, "h2", false)));
        assertEquals("CSV", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("csv", JQuickDataSourceType.FILE, "csv", false)));
        assertEquals("JSON", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("json", JQuickDataSourceType.FILE, "JSON", false)));
    }

    /**
     * 校验内置规则的子类型白名单：数据库覆盖常见库、文件覆盖常见格式，
     * REST/REDIS 不限制子类型，判定大小写不敏感。
     *
     * <pre>
     * -- 白名单决定 isSupportedSubType，用于能力探测
     * SELECT * FROM CLICKHOUSE(...)  -- DATABASE 支持
     * SELECT * FROM PROPERTIES(...)  -- FILE 支持
     * </pre>
     */
    @Test
    void builtInRulesDeclareSubTypeWhiteLists() {
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, "clickhouse"));
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, "DAMENG"));
        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, "UNKNOWN_DB"));
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.FILE, "EXCEL"));
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.FILE, "properties"));
        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.FILE, "MYSQL"));
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.REST, "anything"));
        assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.REDIS, "cluster"));
        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(null, "MYSQL"));
        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, null));
    }

    /**
     * 校验非法入参统一抛 CONFIG_INVALID：配置或大类缺失、以及子类型不是合法标识符。
     *
     * <pre>
     * -- 子类型含连字符或空白会导致连接器代码不合法
     * SELECT * FROM MY-SQL(...);  -- 拒绝
     * </pre>
     */
    @Test
    void resolveRejectsMissingTypeAndIllegalSubType() {
        assertEquals(JQuickErrorCode.CONFIG_INVALID, assertThrows(JQuickBIException.class,
                () -> JQuickBIConnectorTypeResolver.resolve(null)).getErrorCode());
        io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig noType =
                new io.github.paohaijiao.bi.core.query.JQuickDataSourceConfig();
        assertEquals(JQuickErrorCode.CONFIG_INVALID, assertThrows(JQuickBIException.class,
                () -> JQuickBIConnectorTypeResolver.resolve(noType)).getErrorCode());
        assertEquals(JQuickErrorCode.CONFIG_INVALID, assertThrows(JQuickBIException.class,
                () -> JQuickBIConnectorTypeResolver.resolve(
                        JQuickBITestSupport.config("bad", JQuickDataSourceType.DATABASE, null, false)))
                .getErrorCode());
        assertEquals(JQuickErrorCode.CONFIG_INVALID, assertThrows(JQuickBIException.class,
                () -> JQuickBIConnectorTypeResolver.resolve(
                        JQuickBITestSupport.config("bad", JQuickDataSourceType.DATABASE, "MY-SQL", false)))
                .getErrorCode());
    }

    /**
     * 校验运行时注册自定义规则即可扩展新数据库子类型，无需改动解析器；
     * 移除规则后恢复内置白名单，但 resolve 仍对合法标识符保持宽松推导。
     *
     * <pre>
     * -- 自定义规则让 TIDB 成为受支持的数据库连接器
     * SELECT * FROM TIDB(...);
     * </pre>
     */
    @Test
    void customRuleExtendsDatabaseSubTypesWithoutChangingResolver() {
        JQuickBIConnectorTypeRule tidbRule = new SetBackedRule(
                JQuickDataSourceType.DATABASE, "TIDB", "OCEANBASE");

        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, "TIDB"));
        JQuickBIConnectorTypeResolver.registerRule(tidbRule);
        try {
            assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                    JQuickDataSourceType.DATABASE, "TIDB"));
            assertTrue(JQuickBIConnectorTypeResolver.isSupportedSubType(
                    JQuickDataSourceType.DATABASE, "oceanbase"));
            assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                    JQuickDataSourceType.DATABASE, "MYSQL"));
            assertEquals("TIDB", JQuickBIConnectorTypeResolver.resolve(
                    JQuickBITestSupport.config("tidb", JQuickDataSourceType.DATABASE, "tidb", false)));
        } finally {
            JQuickBIConnectorTypeResolver.unregisterRule(tidbRule);
        }
        assertFalse(JQuickBIConnectorTypeResolver.isSupportedSubType(
                JQuickDataSourceType.DATABASE, "TIDB"));
        assertEquals("TIDB", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("tidb", JQuickDataSourceType.DATABASE, "tidb", false)));
    }

    /**
     * 校验自定义规则可覆盖大类的固定连接器代码映射，移除后恢复默认。
     *
     * <pre>
     * -- 覆盖 REST 默认映射为 HTTP 连接器
     * SELECT * FROM HTTP(...);
     * </pre>
     */
    @Test
    void customRuleOverridesFixedConnectorType() {
        JQuickBIConnectorTypeRule httpRule = new FixedRule(JQuickDataSourceType.REST, "HTTP");
        JQuickBIConnectorTypeResolver.registerRule(httpRule);
        try {
            assertEquals("HTTP", JQuickBIConnectorTypeResolver.resolve(
                    JQuickBITestSupport.config("rest", JQuickDataSourceType.REST, null, false)));
        } finally {
            JQuickBIConnectorTypeResolver.unregisterRule(httpRule);
        }
        assertEquals("CURL", JQuickBIConnectorTypeResolver.resolve(
                JQuickBITestSupport.config("rest", JQuickDataSourceType.REST, null, false)));
    }

    /**
     * 校验注册规则本身的参数校验：规则为 null 或未声明大类时抛 PARAM_REQUIRED。
     */
    @Test
    void registerRuleRequiresNonNullRuleAndType() {
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class,
                () -> JQuickBIConnectorTypeResolver.registerRule(null)).getErrorCode());
        assertEquals(JQuickErrorCode.PARAM_REQUIRED, assertThrows(JQuickBIException.class,
                () -> JQuickBIConnectorTypeResolver.registerRule(new FixedRule(null, "X")))
                .getErrorCode());
    }

    /** 按子类型集合声明白名单的自定义规则。 */
    private static final class SetBackedRule implements JQuickBIConnectorTypeRule {

        private final JQuickDataSourceType type;
        private final Set<String> subTypes;

        private SetBackedRule(JQuickDataSourceType type, String... subTypes) {
            this.type = type;
            this.subTypes = Collections.unmodifiableSet(
                    new LinkedHashSet<String>(Arrays.asList(subTypes)));
        }

        @Override
        public JQuickDataSourceType getType() {
            return type;
        }

        @Override
        public Set<String> supportedSubTypes() {
            return subTypes;
        }
    }

    /** 声明固定连接器代码的自定义规则。 */
    private static final class FixedRule implements JQuickBIConnectorTypeRule {

        private final JQuickDataSourceType type;
        private final String connectorType;

        private FixedRule(JQuickDataSourceType type, String connectorType) {
            this.type = type;
            this.connectorType = connectorType;
        }

        @Override
        public JQuickDataSourceType getType() {
            return type;
        }

        @Override
        public String fixedConnectorType() {
            return connectorType;
        }
    }
}
