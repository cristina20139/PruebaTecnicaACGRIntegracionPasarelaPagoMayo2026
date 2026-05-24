package com.acgr.predial.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Properties;

public class AppConfig {

    private final Properties properties = new Properties();

    public AppConfig() {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("application.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("No fue posible cargar application.properties", exception);
        }
    }

    public String getAppName() {
        return getValue("app.name", "APP_NAME", "acgr-predial-servlet");
    }

    public String getEnvironment() {
        return getValue("app.environment", "APP_ENV", "local");
    }

    public String getRequirementId() {
        return getValue("app.requirement.id", "APP_REQUIREMENT_ID", "REQ-UNDEFINED");
    }

    public String getUseCaseId() {
        return getValue("app.usecase.id", "APP_USECASE_ID", "CU-001");
    }

    public String getDatabaseDriver() {
        return getValue("db.driver", "DB_DRIVER", "org.postgresql.Driver");
    }

    public String getDatabaseUrl() {
        String directValue = firstNonBlank(
                System.getenv("DB_URL"),
                properties.getProperty("db.url"));

        if (isNotBlank(directValue)) {
            return directValue;
        }

        String renderValue = firstNonBlank(System.getenv("DATABASE_URL"));
        if (!isNotBlank(renderValue)) {
            return "";
        }

        if (renderValue.startsWith("jdbc:")) {
            return renderValue;
        }

        return toJdbcPostgresUrl(renderValue);
    }

    public String getDatabaseUser() {
        String directValue = firstNonBlank(
                System.getenv("DB_USER"),
                properties.getProperty("db.user"));

        if (isNotBlank(directValue)) {
            return directValue;
        }

        return extractUserFromDatabaseUrl(System.getenv("DATABASE_URL"));
    }

    public String getDatabasePassword() {
        String directValue = firstNonBlank(
                System.getenv("DB_PASSWORD"),
                properties.getProperty("db.password"));

        if (isNotBlank(directValue)) {
            return directValue;
        }

        return extractPasswordFromDatabaseUrl(System.getenv("DATABASE_URL"));
    }

    public String getDatabaseSslMode() {
        return getValue("db.ssl.mode", "DB_SSL_MODE", "");
    }

    public String getDatabaseSchema() {
        return getValue("db.schema", "DB_SCHEMA", "tol");
    }

    public String getProcedureName() {
        return getValue("db.procedure.name", "DB_PROCEDURE_NAME", "sp_consultar_estado_cuenta_predial");
    }

    public boolean isDatabaseConfigured() {
        return isNotBlank(getDatabaseUrl());
    }

    private String getValue(String propertyKey, String envKey, String fallback) {
        return firstNonBlank(System.getenv(envKey), properties.getProperty(propertyKey), fallback);
    }

    private String toJdbcPostgresUrl(String databaseUrl) {
        try {
            URI uri = new URI(databaseUrl);
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getPath() == null ? "" : uri.getPath();
            String query = uri.getQuery();

            StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
                    .append(host)
                    .append(":")
                    .append(port)
                    .append(path);

            if (isNotBlank(query)) {
                jdbcUrl.append("?").append(query);
            }

            return jdbcUrl.toString();
        } catch (URISyntaxException exception) {
            throw new IllegalStateException("DATABASE_URL no tiene un formato valido", exception);
        }
    }

    private String extractUserFromDatabaseUrl(String databaseUrl) {
        return extractUserInfo(databaseUrl, 0);
    }

    private String extractPasswordFromDatabaseUrl(String databaseUrl) {
        return extractUserInfo(databaseUrl, 1);
    }

    private String extractUserInfo(String databaseUrl, int index) {
        if (!isNotBlank(databaseUrl)) {
            return "";
        }

        try {
            URI uri = new URI(databaseUrl);
            String userInfo = uri.getUserInfo();
            if (!isNotBlank(userInfo)) {
                return "";
            }

            String[] parts = userInfo.split(":", 2);
            if (parts.length <= index) {
                return "";
            }

            return parts[index];
        } catch (URISyntaxException exception) {
            throw new IllegalStateException("DATABASE_URL no tiene un formato valido", exception);
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (isNotBlank(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
