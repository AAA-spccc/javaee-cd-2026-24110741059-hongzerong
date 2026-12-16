package com.mediateam.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC 数据库连接工具类
 * 配置读取优先级：环境变量 > JVM 系统属性 > db.properties
 */
public final class DBUtil {

    private static String driver;
    private static String defaultUrl;
    private static String defaultUsername;
    private static String defaultPassword;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
            }
            driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            defaultUrl = props.getProperty("db.url",
                    "jdbc:mysql://localhost:3306/media_team_db?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true");
            defaultUsername = props.getProperty("db.username", "root");
            defaultPassword = props.getProperty("db.password", "123456");
            Class.forName(driver);
        } catch (Exception e) {
            throw new ExceptionInInitializerError("数据库配置初始化失败: " + e.getMessage());
        }
    }

    private DBUtil() {
    }

    private static String resolveConfig(String envKey, String propKey, String fallback) {
        String val = System.getenv(envKey);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        val = System.getProperty(propKey);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        return fallback;
    }

    public static Connection getConnection() throws SQLException {
        String url = resolveConfig("DB_URL", "db.url", defaultUrl);
        String username = resolveConfig("DB_USER", "db.username", defaultUsername);
        String password = resolveConfig("DB_PASSWORD", "db.password", defaultPassword);
        return DriverManager.getConnection(url, username, password);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    public static void close(Connection conn, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException ignored) {
        }
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException ignored) {
        }
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException ignored) {
        }
    }
}
