package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/reclaim?createDatabaseIfNotExist=true";

    private Database() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                setting("DB_URL", DEFAULT_URL),
                setting("DB_USER", "root"),
                setting("DB_PASSWORD", ""));
    }

    public static void initializeSchema() throws SQLException {
        String[] statements = {
                "CREATE TABLE IF NOT EXISTS users ("
                        + "user_id VARCHAR(100) PRIMARY KEY, name VARCHAR(150) NOT NULL, "
                        + "email VARCHAR(255) NOT NULL, password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS items ("
                        + "item_id VARCHAR(100) PRIMARY KEY, title VARCHAR(200) NOT NULL, description TEXT, "
                        + "finder_id VARCHAR(100), location VARCHAR(255), status VARCHAR(20) NOT NULL, found_date VARCHAR(40))",
                "CREATE TABLE IF NOT EXISTS claims ("
                        + "claim_id VARCHAR(100) PRIMARY KEY, item_id VARCHAR(100), claimant_id VARCHAR(100), "
                        + "status VARCHAR(20) NOT NULL, remarks TEXT)",
                "CREATE TABLE IF NOT EXISTS handovers ("
                        + "handover_id VARCHAR(100) PRIMARY KEY, item_id VARCHAR(100), claim_id VARCHAR(100), "
                        + "finder_id VARCHAR(100), owner_id VARCHAR(100), handover_date VARCHAR(40), "
                        + "handover_location VARCHAR(255), remarks TEXT, confirmed BOOLEAN NOT NULL DEFAULT FALSE)",
                "CREATE TABLE IF NOT EXISTS lost_reports ("
                        + "report_id VARCHAR(100) PRIMARY KEY, reported_by_user_id VARCHAR(100), "
                        + "item_name VARCHAR(200) NOT NULL, description TEXT, location VARCHAR(255), report_date VARCHAR(40))"
        };

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.executeUpdate(sql);
            }
        }
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
