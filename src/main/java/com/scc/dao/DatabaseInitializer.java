package com.scc.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    roles TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                );
                """;

        String createMedicinesTable = """
                CREATE TABLE IF NOT EXISTS medicines (
                    medicine_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    batch_number TEXT UNIQUE NOT NULL,
                    name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    quantity INTEGER NOT NULL,
                    expiration_date TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'AVAILABLE',
                    added_by INTEGER,
                    FOREIGN KEY (added_by) REFERENCES users(id) ON DELETE SET NULL
                );
                """;

        String createDistributionsTable = """
                CREATE TABLE IF NOT EXISTS distributions (
                    distribution_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    medicine_id INTEGER NOT NULL,
                    recipient TEXT NOT NULL,
                    quantity_issued INTEGER NOT NULL,
                    date_issued TEXT NOT NULL,
                    issued_by INTEGER NOT NULL,
                    FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id) ON DELETE CASCADE,
                    FOREIGN KEY (issued_by) REFERENCES users(id) ON DELETE RESTRICT
                );
                """;

        String createActivityLogsTable = """
                CREATE TABLE IF NOT EXISTS activity_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    action_type TEXT NOT NULL,
                    description TEXT NOT NULL,
                    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUsersTable);
            stmt.execute(createMedicinesTable);
            stmt.execute(createDistributionsTable);
            stmt.execute(createActivityLogsTable);
            System.out.println("[DB] Database initialized successfully (Foreign Keys ON).");

        } catch (SQLException e) {
            System.err.println("[DB ERROR] Failed to initialize database: " + e.getMessage());
        }
    }
}