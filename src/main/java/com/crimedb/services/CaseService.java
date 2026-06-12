package com.crimedb.services;

import com.crimedb.models.CaseFile;
import com.crimedb.repositories.CaseRepository;
import com.crimedb.utils.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class CaseService {
    private final CaseRepository repository = new CaseRepository();
    private final AuditService auditService = new AuditService();

    public List<CaseFile> findAll() throws SQLException {
        return repository.findAll();
    }

    public int save(CaseFile c) throws SQLException {
        ValidationUtil.requireText(c.getCaseNumber(), "Case number");
        ValidationUtil.requireText(c.getTitle(), "Title");
        if (c.getCaseId() == 0) {
            int id = repository.save(c);
            auditService.log("ADD_CASE", "CASE", String.valueOf(id), c.getTitle());
            return id;
        }
        repository.update(c);
        auditService.log("UPDATE_CASE", "CASE", String.valueOf(c.getCaseId()), c.getTitle());
        return c.getCaseId();
    }
}
