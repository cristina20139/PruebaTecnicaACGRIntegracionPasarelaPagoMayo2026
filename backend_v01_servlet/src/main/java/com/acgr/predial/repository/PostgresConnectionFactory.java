package com.acgr.predial.repository;

import com.acgr.predial.config.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class PostgresConnectionFactory {

    private final AppConfig appConfig;

    public PostgresConnectionFactory(AppConfig appConfig) {
        this.appConfig = appConfig;
        loadDriver();
    }

    public Connection getConnection() throws SQLException {
        String jdbcUrl = appConfig.getDatabaseUrl();
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            throw new IllegalStateException("La base de datos no esta configurada");
        }

        Properties properties = new Properties();
        properties.setProperty("ApplicationName", appConfig.getAppName());

        String user = appConfig.getDatabaseUser();
        if (user != null && !user.trim().isEmpty()) {
            properties.setProperty("user", user);
        }

        String password = appConfig.getDatabasePassword();
        if (password != null && !password.trim().isEmpty()) {
            properties.setProperty("password", password);
        }

        String sslMode = appConfig.getDatabaseSslMode();
        if (sslMode != null && !sslMode.trim().isEmpty()) {
            properties.setProperty("sslmode", sslMode.trim());
        }

        return DriverManager.getConnection(jdbcUrl, properties);
    }

    private void loadDriver() {
        try {
            Class.forName(appConfig.getDatabaseDriver());
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("No fue posible cargar el driver JDBC configurado", exception);
        }
    }
}
