package com.crimedb.services;

import com.crimedb.models.Crime;
import com.crimedb.repositories.CrimeRepository;
import com.crimedb.utils.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class CrimeService {
    private final CrimeRepository repository = new CrimeRepository();
    private final AuditService auditService = new AuditService();

    public List<Crime> search(String keyword, String status, String severity) throws SQLException {
        return repository.search(keyword, status, severity);
    }

    public int save(Crime c) throws SQLException {
        ValidationUtil.requireText(c.getCrimeType(), "Crime type");
        ValidationUtil.requireText(c.getCaseStatus(), "Case status");
        if (c.getCreatedAt() == null) c.setCreatedAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        if (c.getCrimeId() == 0) {
            int id = repository.save(c);
            auditService.log("ADD_CRIME", "CRIME", String.valueOf(id), c.getCrimeType());
            return id;
        }
        repository.update(c);
        auditService.log("UPDATE_CRIME", "CRIME", String.valueOf(c.getCrimeId()), c.getCrimeType());
        return c.getCrimeId();
    }

    public CrimeRepository getRepository() {
        return repository;
    }
}
