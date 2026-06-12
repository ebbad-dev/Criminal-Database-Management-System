package com.crimedb.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL,
                    email TEXT,
                    phone TEXT,
                    status TEXT NOT NULL DEFAULT 'Active',
                    created_at TEXT NOT NULL,
                    last_login_at TEXT
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS criminals (
                    criminal_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    alias_name TEXT,
                    gender TEXT,
                    date_of_birth TEXT,
                    age INTEGER,
                    nationality TEXT,
                    identity_number TEXT,
                    height REAL,
                    weight REAL,
                    eye_color TEXT,
                    hair_color TEXT,
                    identifying_marks TEXT,
                    address TEXT,
                    city TEXT,
                    province_state TEXT,
                    status TEXT,
                    risk_level TEXT,
                    arrest_status TEXT,
                    release_status TEXT,
                    photo_path TEXT,
                    archived INTEGER NOT NULL DEFAULT 0,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS crimes (
                    crime_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    criminal_id INTEGER,
                    crime_type TEXT NOT NULL,
                    crime_category TEXT,
                    description TEXT,
                    location TEXT,
                    city TEXT,
                    date_committed TEXT,
                    date_reported TEXT,
                    severity_level TEXT,
                    legal_section TEXT,
                    case_status TEXT,
                    investigating_officer_id INTEGER,
                    evidence_summary TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL,
                    FOREIGN KEY (criminal_id) REFERENCES criminals(criminal_id),
                    FOREIGN KEY (investigating_officer_id) REFERENCES users(user_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS case_files (
                    case_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    case_number TEXT NOT NULL UNIQUE,
                    title TEXT NOT NULL,
                    description TEXT,
                    assigned_officer_id INTEGER,
                    criminal_id INTEGER,
                    crime_id INTEGER,
                    priority TEXT,
                    status TEXT,
                    opened_date TEXT,
                    closed_date TEXT,
                    remarks TEXT,
                    FOREIGN KEY (assigned_officer_id) REFERENCES users(user_id),
                    FOREIGN KEY (criminal_id) REFERENCES criminals(criminal_id),
                    FOREIGN KEY (crime_id) REFERENCES crimes(crime_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS evidence (
                    evidence_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    case_id INTEGER,
                    evidence_type TEXT NOT NULL,
                    description TEXT,
                    file_path TEXT,
                    collected_by INTEGER,
                    collected_date TEXT,
                    chain_of_custody_notes TEXT,
                    FOREIGN KEY (case_id) REFERENCES case_files(case_id),
                    FOREIGN KEY (collected_by) REFERENCES users(user_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS arrest_records (
                    arrest_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    criminal_id INTEGER,
                    arresting_officer_id INTEGER,
                    arrest_date TEXT,
                    arrest_location TEXT,
                    reason TEXT,
                    custody_status TEXT,
                    notes TEXT,
                    FOREIGN KEY (criminal_id) REFERENCES criminals(criminal_id),
                    FOREIGN KEY (arresting_officer_id) REFERENCES users(user_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS release_records (
                    release_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    criminal_id INTEGER,
                    release_date TEXT,
                    release_reason TEXT,
                    approved_by INTEGER,
                    remarks TEXT,
                    FOREIGN KEY (criminal_id) REFERENCES criminals(criminal_id),
                    FOREIGN KEY (approved_by) REFERENCES users(user_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS audit_logs (
                    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER,
                    action TEXT NOT NULL,
                    entity_type TEXT,
                    entity_id TEXT,
                    timestamp TEXT NOT NULL,
                    details TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(user_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS face_records (
                    face_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    criminal_id INTEGER,
                    image_path TEXT NOT NULL,
                    feature_hash TEXT,
                    created_at TEXT NOT NULL,
                    FOREIGN KEY (criminal_id) REFERENCES criminals(criminal_id)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS report_history (
                    report_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    report_type TEXT NOT NULL,
                    file_path TEXT NOT NULL,
                    generated_by INTEGER,
                    generated_at TEXT NOT NULL,
                    FOREIGN KEY (generated_by) REFERENCES users(user_id)
                )
                """);
        }
    }
}
