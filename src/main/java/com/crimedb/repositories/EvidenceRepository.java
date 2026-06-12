package com.crimedb.repositories;

import com.crimedb.database.DatabaseConnection;
import com.crimedb.models.Evidence;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EvidenceRepository implements CrudRepository<Evidence> {
    @Override
    public List<Evidence> findAll() throws SQLException {
        List<Evidence> evidence = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM evidence ORDER BY collected_date DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) evidence.add(map(rs));
        }
        return evidence;
    }

    @Override
    public Optional<Evidence> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM evidence WHERE evidence_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int save(Evidence e) throws SQLException {
        String sql = "INSERT INTO evidence(case_id,evidence_type,description,file_path,collected_by,collected_date,chain_of_custody_notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, e, false);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    @Override
    public void update(Evidence e) throws SQLException {
        String sql = "UPDATE evidence SET case_id=?, evidence_type=?, description=?, file_path=?, collected_by=?, collected_date=?, chain_of_custody_notes=? WHERE evidence_id=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            fill(ps, e, true);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, Evidence e, boolean includeId) throws SQLException {
        ps.setInt(1, e.getCaseId());
        ps.setString(2, e.getEvidenceType());
        ps.setString(3, e.getDescription());
        ps.setString(4, e.getFilePath());
        ps.setInt(5, e.getCollectedBy());
        ps.setString(6, e.getCollectedDate() == null ? null : e.getCollectedDate().toString());
        ps.setString(7, e.getChainOfCustodyNotes());
        if (includeId) ps.setInt(8, e.getEvidenceId());
    }

    private Evidence map(ResultSet rs) throws SQLException {
        Evidence e = new Evidence();
        e.setEvidenceId(rs.getInt("evidence_id"));
        e.setCaseId(rs.getInt("case_id"));
        e.setEvidenceType(rs.getString("evidence_type"));
        e.setDescription(rs.getString("description"));
        e.setFilePath(rs.getString("file_path"));
        e.setCollectedBy(rs.getInt("collected_by"));
        String date = rs.getString("collected_date");
        e.setCollectedDate(date == null ? null : LocalDate.parse(date));
        e.setChainOfCustodyNotes(rs.getString("chain_of_custody_notes"));
        return e;
    }
}
