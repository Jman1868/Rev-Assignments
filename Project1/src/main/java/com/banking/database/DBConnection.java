package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Loads MySQL connection settings from the classpath and opens JDBC connections.
 */
public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private DBConnection() {
        // Utility class: callers use the static getConnection method.
    }

    /**
     * Opens a database connection using the settings in {@code db.properties}.
     *
     * @return an open JDBC connection; the caller must close it when finished
     * @throws SQLException if the configuration cannot be read, required settings are
     *         missing, or the database connection cannot be opened
     */
    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new SQLException("Database configuration file '" + CONFIG_FILE + "' was not found.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Unable to read database configuration file '" + CONFIG_FILE + "'.", e);
        }

        String url = getRequiredProperty(properties, "db.url");
        String username = getRequiredProperty(properties, "db.username");
        String password = getRequiredProperty(properties, "db.password");

        return DriverManager.getConnection(url, username, password);
    }

    private static String getRequiredProperty(Properties properties, String key) throws SQLException {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException("Required database setting '" + key + "' is missing from " + CONFIG_FILE + ".");
        }
        return value.trim();
    }
}
