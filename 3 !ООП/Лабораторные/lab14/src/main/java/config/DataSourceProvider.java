package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DataSourceProvider {
    public static HikariDataSource open() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv().getOrDefault("ETL_DB_URL", "jdbc:postgresql://localhost:5432/lab14"));
        config.setUsername(System.getenv().getOrDefault("ETL_DB_USER", "postgres"));
        config.setPassword(System.getenv().getOrDefault("ETL_DB_PASSWORD", ""));
        config.setMaximumPoolSize(2);
        return new HikariDataSource(config);
    }
}
