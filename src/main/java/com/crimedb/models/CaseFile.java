package com.crimedb.models;

import java.time.LocalDate;

public class CaseFile {
    private int caseId;
    private String caseNumber;
    private String title;
    private String description;
    private int assignedOfficerId;
    private int criminalId;
    private int crimeId;
    private String priority;
    private String status;
    private LocalDate openedDate;
    private LocalDate closedDate;
    private String remarks;

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }
    public String getCaseNumber() { return caseNumber; }
    public void setCaseNumber(String caseNumber) { this.caseNumber = caseNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getAssignedOfficerId() { return assignedOfficerId; }
    public void setAssignedOfficerId(int assignedOfficerId) { this.assignedOfficerId = assignedOfficerId; }
    public int getCriminalId() { return criminalId; }
    public void setCriminalId(int criminalId) { this.criminalId = criminalId; }
    public int getCrimeId() { return crimeId; }
    public void setCrimeId(int crimeId) { this.crimeId = crimeId; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getOpenedDate() { return openedDate; }
    public void setOpenedDate(LocalDate openedDate) { this.openedDate = openedDate; }
    public LocalDate getClosedDate() { return closedDate; }
    public void setClosedDate(LocalDate closedDate) { this.closedDate = closedDate; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
