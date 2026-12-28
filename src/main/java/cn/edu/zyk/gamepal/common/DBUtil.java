package cn.edu.zyk.gamepal.common;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** JDBC 连接工具类：从 db.properties 读取连接参数。 */
public final class DBUtil {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("未找到 db.properties");
            }
            props.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException | IOException e) {
            throw new ExceptionInInitializerError("数据库配置加载失败: " + e.getMessage());
        }
        // 允许用环境变量覆盖（Docker 部署）
        URL = envOrDefault("DB_URL", props.getProperty("db.url"));
        USER = envOrDefault("DB_USER", props.getProperty("db.username"));
        PASSWORD = envOrDefault("DB_PASSWORD", props.getProperty("db.password"));
    }

    private static String envOrDefault(String envKey, String fallback) {
        String v = System.getenv(envKey);
        return (v != null && !v.isEmpty()) ? v : fallback;
    }

    private DBUtil() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void closeQuietly(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try { r.close(); } catch (Exception ignored) {}
            }
        }
    }
}
