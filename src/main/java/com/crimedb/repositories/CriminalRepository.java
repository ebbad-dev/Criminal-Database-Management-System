package com.crimedb.repositories;

import com.crimedb.database.DatabaseConnection;
import com.crimedb.models.Criminal;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CriminalRepository implements CrudRepository<Criminal> {
    @Override
    public List<Criminal> findAll() throws SQLException {
        return search("", "", "", false);
    }

    public List<Criminal> search(String keyword, String status, String riskLevel, boolean includeArchived) throws SQLException {
        List<Criminal> criminals = new ArrayList<>();
        String sql = """
            SELECT * FROM criminals
            WHERE (? = 1 OR archived = 0)
              AND (? = '' OR lower(full_name) LIKE ? OR lower(alias_name) LIKE ? OR lower(city) LIKE ? OR CAST(criminal_id AS TEXT) LIKE ?)
              AND (? = '' OR status = ?)
              AND (? = '' OR risk_level = ?)
            ORDER BY updated_at DESC
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            String key = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
            ps.setInt(1, includeArchived ? 1 : 0);
            ps.setString(2, keyword == null ? "" : keyword.trim());
            ps.setString(3, key);
            ps.setString(4, key);
            ps.setString(5, key);
            ps.setString(6, key);
            ps.setString(7, status == null ? "" : status);
            ps.setString(8, status == null ? "" : status);
            ps.setString(9, riskLevel == null ? "" : riskLevel);
            ps.setString(10, riskLevel == null ? "" : riskLevel);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) criminals.add(map(rs));
            }
        }
        return criminals;
    }

    @Override
    public Optional<Criminal> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM criminals WHERE criminal_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int save(Criminal c) throws SQLException {
        String sql = """
            INSERT INTO criminals(full_name, alias_name, gender, date_of_birth, age, nationality, identity_number,
            height, weight, eye_color, hair_color, identifying_marks, address, city, province_state, status,
            risk_level, arrest_status, release_status, photo_path, archived, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
    public void update(Criminal c) throws SQLException {
        String sql = """
            UPDATE criminals SET full_name=?, alias_name=?, gender=?, date_of_birth=?, age=?, nationality=?,
            identity_number=?, height=?, weight=?, eye_color=?, hair_color=?, identifying_marks=?, address=?,
            city=?, province_state=?, status=?, risk_level=?, arrest_status=?, release_status=?, photo_path=?,
            archived=?, created_at=?, updated_at=? WHERE criminal_id=?
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            fill(ps, c, true);
            ps.executeUpdate();
        }
    }

    public void archive(int criminalId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE criminals SET archived=1, updated_at=? WHERE criminal_id=?")) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setInt(2, criminalId);
            ps.executeUpdate();
        }
    }

    public int countWhere(String column, String value) throws SQLException {
        String sql = "SELECT COUNT(*) FROM criminals WHERE archived=0 AND " + column + "=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countActive() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM criminals WHERE archived=0");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<String[]> statusCounts() throws SQLException {
        return grouped("status");
    }

    private List<String[]> grouped(String column) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT " + column + ", COUNT(*) total FROM criminals WHERE archived=0 GROUP BY " + column;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) rows.add(new String[]{rs.getString(1), String.valueOf(rs.getInt(2))});
        }
        return rows;
    }

    private void fill(PreparedStatement ps, Criminal c, boolean includeId) throws SQLException {
        ps.setString(1, c.getFullName());
        ps.setString(2, c.getAliasName());
        ps.setString(3, c.getGender());
        ps.setString(4, safeDate(c.getDateOfBirth()));
        ps.setInt(5, c.getAge());
        ps.setString(6, c.getNationality());
        ps.setString(7, c.getIdentityNumber());
        ps.setDouble(8, c.getHeight());
        ps.setDouble(9, c.getWeight());
        ps.setString(10, c.getEyeColor());
        ps.setString(11, c.getHairColor());
        ps.setString(12, c.getIdentifyingMarks());
        ps.setString(13, c.getAddress());
        ps.setString(14, c.getCity());
        ps.setString(15, c.getProvinceState());
        ps.setString(16, c.getStatus());
        ps.setString(17, c.getRiskLevel());
        ps.setString(18, c.getArrestStatus());
        ps.setString(19, c.getReleaseStatus());
        ps.setString(20, c.getPhotoPath());
        ps.setInt(21, c.isArchived() ? 1 : 0);
        ps.setString(22, safeDateTime(c.getCreatedAt()));
        ps.setString(23, safeDateTime(c.getUpdatedAt()));
        if (includeId) ps.setInt(24, c.getCriminalId());
    }

    private Criminal map(ResultSet rs) throws SQLException {
        Criminal c = new Criminal();
        c.setCriminalId(rs.getInt("criminal_id"));
        c.setFullName(rs.getString("full_name"));
        c.setAliasName(rs.getString("alias_name"));
        c.setGender(rs.getString("gender"));
        c.setDateOfBirth(parseDate(rs.getString("date_of_birth")));
        c.setAge(rs.getInt("age"));
        c.setNationality(rs.getString("nationality"));
        c.setIdentityNumber(rs.getString("identity_number"));
        c.setHeight(rs.getDouble("height"));
        c.setWeight(rs.getDouble("weight"));
        c.setEyeColor(rs.getString("eye_color"));
        c.setHairColor(rs.getString("hair_color"));
        c.setIdentifyingMarks(rs.getString("identifying_marks"));
        c.setAddress(rs.getString("address"));
        c.setCity(rs.getString("city"));
        c.setProvinceState(rs.getString("province_state"));
        c.setStatus(rs.getString("status"));
        c.setRiskLevel(rs.getString("risk_level"));
        c.setArrestStatus(rs.getString("arrest_status"));
        c.setReleaseStatus(rs.getString("release_status"));
        c.setPhotoPath(rs.getString("photo_path"));
        c.setArchived(rs.getInt("archived") == 1);
        c.setCreatedAt(parseDateTime(rs.getString("created_at")));
        c.setUpdatedAt(parseDateTime(rs.getString("updated_at")));
        return c;
    }

    private LocalDate parseDate(String value) { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
    private LocalDateTime parseDateTime(String value) { return value == null || value.isBlank() ? null : LocalDateTime.parse(value); }
    private String safeDate(LocalDate value) { return value == null ? null : value.toString(); }
    private String safeDateTime(LocalDateTime value) { return value == null ? null : value.toString(); }
}
