package com.supermarket.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place to open a PostgreSQL connection.
 * Edit the constants below (or set the matching environment variables)
 * to point at your own database, created from sql/schema.sql.
 */
public final class DBConnection {

    // ---- Connection settings -------------------------------------------------
    // You can either hard-code them here, or export environment variables:
    //   DB_URL, DB_USER, DB_PASSWORD
    private static final String DEFAULT_URL  = "jdbc:postgresql://localhost:5432/supermarket_db";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASS = "postgres";

    private static final String URL  = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
    private static final String USER = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
    private static final String PASS = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASS);

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Quick way to check the DB is reachable before showing the UI. */
    public static boolean testConnection() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
