package com.reclaim.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class Database {
    private static final Properties CONFIG = loadConfig();

    private Database() {}

    private static Properties loadConfig() {
        Properties properties = new Properties();
        properties.setProperty("db.url", "jdbc:mysql://localhost:3306/rclaim");
        properties.setProperty("db.user", "root");
        properties.setProperty("db.password", "");

        try (InputStream input = Database.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input != null) properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Could not load database.properties", e);
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Add mysql-connector-j to the project.", e);
        }

        String url = CONFIG.getProperty("db.url");
        String serverUrl = url;
        int slash = serverUrl.lastIndexOf('/');
        if (slash > 0) serverUrl = serverUrl.substring(0, slash + 1);

        try (Connection serverConnection = DriverManager.getConnection(
                serverUrl, CONFIG.getProperty("db.user"), CONFIG.getProperty("db.password"));
             Statement statement = serverConnection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS rclaim");
        }

        Connection connection = DriverManager.getConnection(
                url, CONFIG.getProperty("db.user"), CONFIG.getProperty("db.password"));
        initializeSchema(connection);
        return connection;
    }

    private static void initializeSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "user_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(150) NOT NULL UNIQUE, phone VARCHAR(30), password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL"
                    + ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS items ("
                    + "item_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL, description TEXT, "
                    + "category VARCHAR(30) NOT NULL, status VARCHAR(30) NOT NULL, found_location VARCHAR(255), "
                    + "current_location VARCHAR(255), finder_id INT"
                    + ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS lost_reports ("
                    + "report_id INT AUTO_INCREMENT PRIMARY KEY, item_id INT, finder_id INT, date_reported DATE, "
                    + "report_description TEXT"
                    + ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS claims ("
                    + "claim_id INT AUTO_INCREMENT PRIMARY KEY, item_id INT, student_id INT, finder_id INT, "
                    + "claim_status VARCHAR(30) NOT NULL, claim_date DATETIME, verification_remarks TEXT, "
                    + "proof_id INT, proof_item_id INT, proof_student_id INT, item_colour VARCHAR(100), brand VARCHAR(100), "
                    + "identifying_description TEXT, additional_details TEXT, submission_date DATETIME"
                    + ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS handovers ("
                    + "handover_id INT AUTO_INCREMENT PRIMARY KEY, item_id INT, claim_id INT, finder_id INT, owner_id INT, "
                    + "handover_date DATETIME, handover_location VARCHAR(255), remarks TEXT, confirmed BOOLEAN"
                    + ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS notifications ("
                    + "notification_id INT AUTO_INCREMENT PRIMARY KEY, recipient_id INT NOT NULL, "
                    + "message TEXT NOT NULL, created_at DATETIME NOT NULL, is_read BOOLEAN NOT NULL DEFAULT FALSE"
                    + ")");
        }
    }
}
