package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DataSourceProvider implements AutoCloseable {
    private final String url;
    private final String user;
    private final String password;
    private final HikariDataSource dataSource;

    public DataSourceProvider() {
        Properties properties = loadProperties();
        url = System.getenv().getOrDefault("LAB12_DB_URL", properties.getProperty("db.url"));
        user = System.getenv().getOrDefault("LAB12_DB_USER", properties.getProperty("db.user"));
        password = System.getenv().getOrDefault("LAB12_DB_PASSWORD", properties.getProperty("db.password"));

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(Integer.parseInt(properties.getProperty("db.pool.maximum-size")));
        config.setMinimumIdle(Integer.parseInt(properties.getProperty("db.pool.minimum-idle")));
        dataSource = new HikariDataSource(config);
    }

    private static Properties loadProperties() {
        try (InputStream stream = DataSourceProvider.class.getResourceAsStream("/application.properties")) {
            if (stream == null) {
                throw new IllegalStateException("Файл application.properties не найден в ресурсах приложения.");
            }
            Properties properties = new Properties();
            properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать application.properties.", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public Connection getDirectConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public <T> T inTransaction(Transaction<T> transaction) throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = transaction.run(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    @FunctionalInterface
    public interface Transaction<T> {
        T run(Connection conn) throws SQLException;
    }

    @Override
    public void close() {
        dataSource.close();
    }
}
