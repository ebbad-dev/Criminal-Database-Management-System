package com.crimedb.repositories;

import com.crimedb.database.DatabaseConnection;
import com.crimedb.models.CaseFile;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CaseRepository implements CrudRepository<CaseFile> {
    @Override
    public List<CaseFile> findAll() throws SQLException {
        List<CaseFile> cases = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM case_files ORDER BY opened_date DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) cases.add(map(rs));
        }
        return cases;
    }

    @Override
    public Optional<CaseFile> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM case_files WHERE case_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int save(CaseFile c) throws SQLException {
        String sql = """
            INSERT INTO case_files(case_number,title,description,assigned_officer_id,criminal_id,crime_id,priority,status,opened_date,closed_date,remarks)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
    public void update(CaseFile c) throws SQLException {
        String sql = """
            UPDATE case_files SET case_number=?, title=?, description=?, assigned_officer_id=?, criminal_id=?,
            crime_id=?, priority=?, status=?, opened_date=?, closed_date=?, remarks=? WHERE case_id=?
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            fill(ps, c, true);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, CaseFile c, boolean includeId) throws SQLException {
        ps.setString(1, c.getCaseNumber());
        ps.setString(2, c.getTitle());
        ps.setString(3, c.getDescription());
        ps.setInt(4, c.getAssignedOfficerId());
        ps.setInt(5, c.getCriminalId());
        ps.setInt(6, c.getCrimeId());
        ps.setString(7, c.getPriority());
        ps.setString(8, c.getStatus());
        ps.setString(9, safeDate(c.getOpenedDate()));
        ps.setString(10, safeDate(c.getClosedDate()));
        ps.setString(11, c.getRemarks());
        if (includeId) ps.setInt(12, c.getCaseId());
    }

    private CaseFile map(ResultSet rs) throws SQLException {
        CaseFile c = new CaseFile();
        c.setCaseId(rs.getInt("case_id"));
        c.setCaseNumber(rs.getString("case_number"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setAssignedOfficerId(rs.getInt("assigned_officer_id"));
        c.setCriminalId(rs.getInt("criminal_id"));
        c.setCrimeId(rs.getInt("crime_id"));
        c.setPriority(rs.getString("priority"));
        c.setStatus(rs.getString("status"));
        c.setOpenedDate(parseDate(rs.getString("opened_date")));
        c.setClosedDate(parseDate(rs.getString("closed_date")));
        c.setRemarks(rs.getString("remarks"));
        return c;
    }

    private LocalDate parseDate(String value) { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
    private String safeDate(LocalDate value) { return value == null ? null : value.toString(); }
}
