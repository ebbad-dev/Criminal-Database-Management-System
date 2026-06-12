package com.crimedb.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Crime {
    private int crimeId;
    private int criminalId;
    private String crimeType;
    private String crimeCategory;
    private String description;
    private String location;
    private String city;
    private LocalDate dateCommitted;
    private LocalDate dateReported;
    private String severityLevel;
    private String legalSection;
    private String caseStatus;
    private int investigatingOfficerId;
    private String evidenceSummary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public int getCrimeId() { return crimeId; }
    public void setCrimeId(int crimeId) { this.crimeId = crimeId; }
    public int getCriminalId() { return criminalId; }
    public void setCriminalId(int criminalId) { this.criminalId = criminalId; }
    public String getCrimeType() { return crimeType; }
    public void setCrimeType(String crimeType) { this.crimeType = crimeType; }
    public String getCrimeCategory() { return crimeCategory; }
    public void setCrimeCategory(String crimeCategory) { this.crimeCategory = crimeCategory; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public LocalDate getDateCommitted() { return dateCommitted; }
    public void setDateCommitted(LocalDate dateCommitted) { this.dateCommitted = dateCommitted; }
    public LocalDate getDateReported() { return dateReported; }
    public void setDateReported(LocalDate dateReported) { this.dateReported = dateReported; }
    public String getSeverityLevel() { return severityLevel; }
    public void setSeverityLevel(String severityLevel) { this.severityLevel = severityLevel; }
    public String getLegalSection() { return legalSection; }
    public void setLegalSection(String legalSection) { this.legalSection = legalSection; }
    public String getCaseStatus() { return caseStatus; }
    public void setCaseStatus(String caseStatus) { this.caseStatus = caseStatus; }
    public int getInvestigatingOfficerId() { return investigatingOfficerId; }
    public void setInvestigatingOfficerId(int investigatingOfficerId) { this.investigatingOfficerId = investigatingOfficerId; }
    public String getEvidenceSummary() { return evidenceSummary; }
    public void setEvidenceSummary(String evidenceSummary) { this.evidenceSummary = evidenceSummary; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
