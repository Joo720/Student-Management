package com.studentmgmt.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralizes PostgreSQL JDBC connection creation using settings from db.properties.
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Could not find " + PROPERTIES_FILE + " on the classpath.");
            }
            PROPERTIES.load(input);
            // Explicitly register the PostgreSQL driver for servlet containers that do not auto-scan
            Class.forName("org.postgresql.Driver");
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load " + PROPERTIES_FILE + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("PostgreSQL JDBC Driver not found on classpath: " + e.getMessage());
        }
    }

    private DBConnection() {
        // Utility class; prevent instantiation
    }

    /**
     * Opens a new JDBC connection to the configured PostgreSQL database.
     * Callers must close the returned Connection (typically via try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        String url = PROPERTIES.getProperty("db.url");
        String username = PROPERTIES.getProperty("db.username");
        String password = PROPERTIES.getProperty("db.password");
        return DriverManager.getConnection(url, username, password);
    }
}
