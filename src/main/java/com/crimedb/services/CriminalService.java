package com.crimedb.services;

import com.crimedb.models.Criminal;
import com.crimedb.repositories.CriminalRepository;
import com.crimedb.utils.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class CriminalService {
    private final CriminalRepository repository = new CriminalRepository();
    private final AuditService auditService = new AuditService();

    public List<Criminal> search(String keyword, String status, String risk, boolean includeArchived) throws SQLException {
        return repository.search(keyword, status, risk, includeArchived);
    }

    public int save(Criminal c) throws SQLException {
        ValidationUtil.requireText(c.getFullName(), "Full name");
        ValidationUtil.requireText(c.getStatus(), "Status");
        ValidationUtil.requireText(c.getRiskLevel(), "Risk level");
        c.calculateAge();
        c.setUpdatedAt(LocalDateTime.now());
        if (c.getCreatedAt() == null) c.setCreatedAt(LocalDateTime.now());
        if (c.getCriminalId() == 0) {
            int id = repository.save(c);
            auditService.log("ADD_CRIMINAL", "CRIMINAL", String.valueOf(id), c.getFullName());
            return id;
        }
        repository.update(c);
        auditService.log("UPDATE_CRIMINAL", "CRIMINAL", String.valueOf(c.getCriminalId()), c.getFullName());
        return c.getCriminalId();
    }

    public void archive(Criminal c) throws SQLException {
        repository.archive(c.getCriminalId());
        auditService.log("ARCHIVE_CRIMINAL", "CRIMINAL", String.valueOf(c.getCriminalId()), c.getFullName());
    }

    public CriminalRepository getRepository() {
        return repository;
    }
}
