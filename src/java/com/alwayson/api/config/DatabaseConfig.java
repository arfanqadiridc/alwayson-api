package com.alwayson.api.config;

import com.alwayson.api.util.CryptoUtils;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

@Configuration
public class DatabaseConfig {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String encryptedPassword;

    @Bean
    @org.springframework.context.annotation.Primary
    public DataSource dataSource() {
        System.out.println("[DB] Initializing Robust Connection Pool (HikariCP)...");
        
        // Physically decrypt the AES encoded connection password
        String plainPassword = CryptoUtils.decrypt(encryptedPassword);
        
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(plainPassword);
        
        // Robust Driver configuration
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        
        // Performance & Robustness Optimizations
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000); // 30 seconds
        config.setIdleTimeout(600000);     // 10 minutes
        config.setMaxLifetime(1800000);    // 30 minutes
        
        // Connection validation and leak detection
        config.setConnectionTestQuery("SELECT 1");
        config.setLeakDetectionThreshold(2000); // 2 seconds
        
        // MySQL specific optimizations for Stored Procedures and caching
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");
        config.addDataSourceProperty("useLocalSessionState", "true");
        config.addDataSourceProperty("rewriteBatchedStatements", "true");
        config.addDataSourceProperty("cacheResultSetMetadata", "true");
        config.addDataSourceProperty("cacheServerConfiguration", "true");
        config.addDataSourceProperty("elideSetAutoCommits", "true");
        config.addDataSourceProperty("maintainTimeStats", "false");

        return new HikariDataSource(config);
    }
}
