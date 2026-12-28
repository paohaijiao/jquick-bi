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
package io.github.paohaijiao.bi.store.storage;

import com.github.paohaijiao.spi.anno.Priority;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.sql.*;
import java.util.*;

/**
 * JDBC 存储。默认使用内存 H2，参数化读写并在单事务内完成批量替换。
 */
@Priority(300)
public final class JQuickJdbcStorage extends JQuickAbstractStorage {

    public static final String BACKEND_TYPE = "jdbc";

    public static final String URL_PROPERTY = "jquick.bi.store.jdbc.url";

    public static final String USER_PROPERTY = "jquick.bi.store.jdbc.user";

    public static final String PASSWORD_PROPERTY = "jquick.bi.store.jdbc.password";

    public static final String TABLE = "JQUICK_BI_STORE";

    public static final String DDL_H2 = "CREATE TABLE IF NOT EXISTS " + TABLE
            + " (NAMESPACE VARCHAR(255) NOT NULL, DOC_KEY VARCHAR(255) NOT NULL, "
            + "CONTENT CLOB NOT NULL, PRIMARY KEY (NAMESPACE, DOC_KEY))";

    public static final String DDL_MYSQL = "CREATE TABLE IF NOT EXISTS " + TABLE
            + " (NAMESPACE VARCHAR(255) NOT NULL, DOC_KEY VARCHAR(255) NOT NULL, "
            + "CONTENT TEXT NOT NULL, PRIMARY KEY (NAMESPACE, DOC_KEY))";

    public static final String DDL_POSTGRES = "CREATE TABLE IF NOT EXISTS " + TABLE
            + " (NAMESPACE VARCHAR(255) NOT NULL, DOC_KEY VARCHAR(255) NOT NULL, "
            + "CONTENT TEXT NOT NULL, PRIMARY KEY (NAMESPACE, DOC_KEY))";

    private static final String SELECT_CONTENT = "SELECT CONTENT FROM " + TABLE
            + " WHERE NAMESPACE = ? AND DOC_KEY = ?";

    private static final String SELECT_EXISTS = "SELECT 1 FROM " + TABLE
            + " WHERE NAMESPACE = ? AND DOC_KEY = ?";

    private static final String SELECT_KEYS = "SELECT DOC_KEY FROM " + TABLE
            + " WHERE NAMESPACE = ?";

    private static final String SELECT_NAMESPACES = "SELECT DISTINCT NAMESPACE FROM " + TABLE;

    private static final String UPDATE_CONTENT = "UPDATE " + TABLE
            + " SET CONTENT = ? WHERE NAMESPACE = ? AND DOC_KEY = ?";

    private static final String INSERT_CONTENT = "INSERT INTO " + TABLE
            + " (NAMESPACE, DOC_KEY, CONTENT) VALUES (?, ?, ?)";

    private static final String DELETE_CONTENT = "DELETE FROM " + TABLE
            + " WHERE NAMESPACE = ? AND DOC_KEY = ?";

    private static final String DELETE_ALL = "DELETE FROM " + TABLE;

    private final String url;

    private final String user;

    private final String password;

    private volatile boolean initialized;

    /**
     * 使用系统属性或默认 H2 内存库创建存储。
     */
    public JQuickJdbcStorage() {
        this(property(URL_PROPERTY, "jdbc:h2:mem:jquick_bi_store;DB_CLOSE_DELAY=-1"),
                property(USER_PROPERTY, "sa"),
                System.getProperty(PASSWORD_PROPERTY, ""));
    }

    /**
     * 使用指定 JDBC 连接参数创建存储。
     *
     * @param url      JDBC URL
     * @param user     用户名
     * @param password 密码
     */
    public JQuickJdbcStorage(String url, String user, String password) {
        if (url == null || url.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "JDBC URL 不能为空");
        }
        this.url = url;
        this.user = user == null ? "" : user;
        this.password = password == null ? "" : password;
    }

    private static String property(String key, String fallback) {
        String value = System.getProperty(key);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    @Override
    protected String backendType() {
        return BACKEND_TYPE;
    }

    /**
     * 返回当前使用的 DDL。
     *
     * @return 建表语句
     */
    public String ddl() {
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains("mysql")) {
            return DDL_MYSQL;
        }
        if (lower.contains("postgresql") || lower.contains("postgres")) {
            return DDL_POSTGRES;
        }
        return DDL_H2;
    }

    private synchronized void initialize() {
        if (initialized) {
            return;
        }
        try (Connection connection = connection(); Statement statement = connection.createStatement()) {
            statement.execute(ddl());
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "初始化 JDBC 存储失败: " + failure.getMessage(), failure);
        }
        initialized = true;
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    protected void doSave(String namespace, String key, Map<String, Object> document) {
        initialize();
        String content = JQuickDocumentCodec.toJson(document);
        try (Connection connection = connection()) {
            connection.setAutoCommit(false);
            try {
                boolean updated = false;
                try (PreparedStatement statement = connection.prepareStatement(UPDATE_CONTENT)) {
                    statement.setString(1, content);
                    statement.setString(2, namespace);
                    statement.setString(3, key);
                    updated = statement.executeUpdate() > 0;
                }
                if (!updated) {
                    try (PreparedStatement statement = connection.prepareStatement(INSERT_CONTENT)) {
                        statement.setString(1, namespace);
                        statement.setString(2, key);
                        statement.setString(3, content);
                        statement.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException failure) {
                connection.rollback();
                throw failure;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 写入失败: " + namespace + "/" + key, failure);
        }
    }

    @Override
    protected Map<String, Object> doLoad(String namespace, String key) {
        initialize();
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(SELECT_CONTENT)) {
            statement.setString(1, namespace);
            statement.setString(2, key);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return JQuickDocumentCodec.fromJson(result.getString(1));
            }
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 读取失败: " + namespace + "/" + key, failure);
        }
    }

    @Override
    protected void doDelete(String namespace, String key) {
        initialize();
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(DELETE_CONTENT)) {
            statement.setString(1, namespace);
            statement.setString(2, key);
            statement.executeUpdate();
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 删除失败: " + namespace + "/" + key, failure);
        }
    }

    @Override
    protected boolean doExists(String namespace, String key) {
        initialize();
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(SELECT_EXISTS)) {
            statement.setString(1, namespace);
            statement.setString(2, key);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 存在性检查失败: " + namespace + "/" + key, failure);
        }
    }

    @Override
    protected List<String> doList(String namespace) {
        initialize();
        List<String> keys = new ArrayList<String>();
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(SELECT_KEYS)) {
            statement.setString(1, namespace);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    keys.add(result.getString(1));
                }
            }
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 键清单读取失败: " + namespace, failure);
        }
        return keys;
    }

    @Override
    protected Map<String, List<String>> doNamespaces() {
        initialize();
        Map<String, List<String>> result = new LinkedHashMap<String, List<String>>();
        try (Connection connection = connection();
             Statement statement = connection.createStatement();
             ResultSet namespaces = statement.executeQuery(SELECT_NAMESPACES)) {
            List<String> names = new ArrayList<String>();
            while (namespaces.next()) {
                names.add(namespaces.getString(1));
            }
            for (String namespace : names) {
                result.put(namespace, doList(namespace));
            }
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 命名空间读取失败", failure);
        }
        return result;
    }

    @Override
    protected void doReplaceAll(List<JQuickStoreBackup.Entry> entries) {
        initialize();
        try (Connection connection = connection()) {
            connection.setAutoCommit(false);
            try {
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate(DELETE_ALL);
                }
                try (PreparedStatement statement = connection.prepareStatement(INSERT_CONTENT)) {
                    for (JQuickStoreBackup.Entry entry : entries) {
                        statement.setString(1, entry.getNamespace());
                        statement.setString(2, entry.getKey());
                        statement.setString(3, JQuickDocumentCodec.toJson(entry.getContent()));
                        statement.executeUpdate();
                    }
                }
                connection.commit();
            } catch (RuntimeException | SQLException failure) {
                connection.rollback();
                throw failure;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException failure) {
            throw JQuickBIException.of(JQuickErrorCode.STORAGE_FAILED,
                    "JDBC 备份恢复失败: " + failure.getMessage(), failure);
        }
    }
}
