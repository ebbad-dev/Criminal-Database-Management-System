package com.crimedb.repositories;

import com.crimedb.database.DatabaseConnection;
import com.crimedb.models.Crime;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CrimeRepository implements CrudRepository<Crime> {
    @Override
    public List<Crime> findAll() throws SQLException {
        List<Crime> crimes = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM crimes ORDER BY date_reported DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) crimes.add(map(rs));
        }
        return crimes;
    }

    public List<Crime> search(String keyword, String status, String severity) throws SQLException {
        List<Crime> crimes = new ArrayList<>();
        String sql = """
            SELECT * FROM crimes
            WHERE (? = '' OR lower(crime_type) LIKE ? OR lower(city) LIKE ? OR CAST(crime_id AS TEXT) LIKE ?)
              AND (? = '' OR case_status = ?)
              AND (? = '' OR severity_level = ?)
            ORDER BY date_reported DESC
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            String key = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
            ps.setString(1, keyword == null ? "" : keyword.trim());
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            ps.setString(5, status == null ? "" : status);
            ps.setString(6, status == null ? "" : status);
            ps.setString(7, severity == null ? "" : severity);
            ps.setString(8, severity == null ? "" : severity);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) crimes.add(map(rs));
            }
        }
        return crimes;
    }

    public List<Crime> findByCriminalId(int criminalId) throws SQLException {
        List<Crime> crimes = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM crimes WHERE criminal_id=? ORDER BY date_reported DESC")) {
            ps.setInt(1, criminalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) crimes.add(map(rs));
            }
        }
        return crimes;
    }

    @Override
    public Optional<Crime> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM crimes WHERE crime_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int save(Crime c) throws SQLException {
        String sql = """
            INSERT INTO crimes(criminal_id, crime_type, crime_category, description, location, city, date_committed,
            date_reported, severity_level, legal_section, case_status, investigating_officer_id, evidence_summary,
            created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, c, false);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    @Override
    public void update(Crime c) throws SQLException {
        String sql = """
            UPDATE crimes SET criminal_id=?, crime_type=?, crime_category=?, description=?, location=?, city=?,
            date_committed=?, date_reported=?, severity_level=?, legal_section=?, case_status=?,
            investigating_officer_id=?, evidence_summary=?, created_at=?, updated_at=? WHERE crime_id=?
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            fill(ps, c, true);
            ps.executeUpdate();
        }
    }

    public int countActiveCases() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM crimes WHERE case_status NOT IN ('Closed','Convicted')")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countClosedCases() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM crimes WHERE case_status IN ('Closed','Convicted')")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<String[]> crimeTypeCounts() throws SQLException {
        List<String[]> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT crime_type, COUNT(*) total FROM crimes GROUP BY crime_type ORDER BY total DESC LIMIT 8");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) rows.add(new String[]{rs.getString(1), String.valueOf(rs.getInt(2))});
        }
        return rows;
    }

    private void fill(PreparedStatement ps, Crime c, boolean includeId) throws SQLException {
        ps.setInt(1, c.getCriminalId());
        ps.setString(2, c.getCrimeType());
        ps.setString(3, c.getCrimeCategory());
        ps.setString(4, c.getDescription());
        ps.setString(5, c.getLocation());
        ps.setString(6, c.getCity());
        ps.setString(7, safeDate(c.getDateCommitted()));
        ps.setString(8, safeDate(c.getDateReported()));
        ps.setString(9, c.getSeverityLevel());
        ps.setString(10, c.getLegalSection());
        ps.setString(11, c.getCaseStatus());
        ps.setInt(12, c.getInvestigatingOfficerId());
        ps.setString(13, c.getEvidenceSummary());
        ps.setString(14, safeDateTime(c.getCreatedAt()));
        ps.setString(15, safeDateTime(c.getUpdatedAt()));
        if (includeId) ps.setInt(16, c.getCrimeId());
    }

    private Crime map(ResultSet rs) throws SQLException {
        Crime c = new Crime();
        c.setCrimeId(rs.getInt("crime_id"));
        c.setCriminalId(rs.getInt("criminal_id"));
        c.setCrimeType(rs.getString("crime_type"));
        c.setCrimeCategory(rs.getString("crime_category"));
        c.setDescription(rs.getString("description"));
        c.setLocation(rs.getString("location"));
        c.setCity(rs.getString("city"));
        c.setDateCommitted(parseDate(rs.getString("date_committed")));
        c.setDateReported(parseDate(rs.getString("date_reported")));
        c.setSeverityLevel(rs.getString("severity_level"));
        c.setLegalSection(rs.getString("legal_section"));
        c.setCaseStatus(rs.getString("case_status"));
        c.setInvestigatingOfficerId(rs.getInt("investigating_officer_id"));
        c.setEvidenceSummary(rs.getString("evidence_summary"));
        c.setCreatedAt(parseDateTime(rs.getString("created_at")));
        c.setUpdatedAt(parseDateTime(rs.getString("updated_at")));
        return c;
    }

    private LocalDate parseDate(String value) { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
    private LocalDateTime parseDateTime(String value) { return value == null || value.isBlank() ? null : LocalDateTime.parse(value); }
    private String safeDate(LocalDate value) { return value == null ? null : value.toString(); }
    private String safeDateTime(LocalDateTime value) { return value == null ? null : value.toString(); }
}
