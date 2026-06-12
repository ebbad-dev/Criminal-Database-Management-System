package com.crimedb.services;

import com.crimedb.models.Evidence;
import com.crimedb.repositories.EvidenceRepository;
import com.crimedb.utils.FileUtil;
import com.crimedb.utils.ValidationUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class EvidenceService {
    private final EvidenceRepository repository = new EvidenceRepository();
    private final AuditService auditService = new AuditService();

    public List<Evidence> findAll() throws SQLException {
        return repository.findAll();
    }

    public int save(Evidence e, Path selectedFile) throws SQLException, IOException {
        ValidationUtil.requireText(e.getEvidenceType(), "Evidence type");
        if (selectedFile != null) {
            e.setFilePath(FileUtil.copyToFolder(selectedFile, FileUtil.EVIDENCE));
        }
        if (e.getEvidenceId() == 0) {
            int id = repository.save(e);
            auditService.log("UPLOAD_EVIDENCE", "EVIDENCE", String.valueOf(id), e.getDescription());
            return id;
        }
        repository.update(e);
        auditService.log("UPDATE_EVIDENCE", "EVIDENCE", String.valueOf(e.getEvidenceId()), e.getDescription());
        return e.getEvidenceId();
    }
}
