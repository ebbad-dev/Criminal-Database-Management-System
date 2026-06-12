package com.crimedb.models;

import java.time.LocalDate;

public class Evidence {
    private int evidenceId;
    private int caseId;
    private String evidenceType;
    private String description;
    private String filePath;
    private int collectedBy;
    private LocalDate collectedDate;
    private String chainOfCustodyNotes;

    public int getEvidenceId() { return evidenceId; }
    public void setEvidenceId(int evidenceId) { this.evidenceId = evidenceId; }
    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }
    public String getEvidenceType() { return evidenceType; }
    public void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public int getCollectedBy() { return collectedBy; }
    public void setCollectedBy(int collectedBy) { this.collectedBy = collectedBy; }
    public LocalDate getCollectedDate() { return collectedDate; }
    public void setCollectedDate(LocalDate collectedDate) { this.collectedDate = collectedDate; }
    public String getChainOfCustodyNotes() { return chainOfCustodyNotes; }
    public void setChainOfCustodyNotes(String chainOfCustodyNotes) { this.chainOfCustodyNotes = chainOfCustodyNotes; }
}
