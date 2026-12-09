package com.gymcentre.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database utility class that manages JDBC connections.
 * Reads configuration from db.properties on the classpath.
 * 
 * Usage:
 *   Connection conn = DatabaseUtil.getConnection();
 *   // ... use the connection ...
 *   DatabaseUtil.closeConnection(conn);
 */
public class DatabaseUtil {

    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;

    // Load database properties once when the class is first used
    static {
        try (InputStream input = DatabaseUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new RuntimeException("db.properties not found on classpath.");
            }

            Properties props = new Properties();
            props.load(input);

            String driver = props.getProperty("db.driver");
            URL = props.getProperty("db.url");
            USERNAME = props.getProperty("db.username");
            PASSWORD = props.getProperty("db.password");

            // Register the JDBC driver
            Class.forName(driver);

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialise database configuration.", e);
        }
    }

    /**
     * Returns a new database connection.
     * The caller is responsible for closing the connection.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Closes a database connection safely, ignoring null values.
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Closes an AutoCloseable resource safely (Statement, ResultSet, etc.).
     */
    public static void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                System.err.println("Error closing resource: " + e.getMessage());
            }
        }
    }
}
