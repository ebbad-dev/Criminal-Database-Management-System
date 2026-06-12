package com.crimedb.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class Criminal {
    private int criminalId;
    private String fullName;
    private String aliasName;
    private String gender;
    private LocalDate dateOfBirth;
    private int age;
    private String nationality;
    private String identityNumber;
    private double height;
    private double weight;
    private String eyeColor;
    private String hairColor;
    private String identifyingMarks;
    private String address;
    private String city;
    private String provinceState;
    private String status;
    private String riskLevel;
    private String arrestStatus;
    private String releaseStatus;
    private String photoPath;
    private boolean archived;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Aggregation: a Criminal can be associated with many Crime records.
    private final List<Crime> crimes = new ArrayList<>();

    public int calculateAge() {
        if (dateOfBirth == null) {
            return age;
        }
        age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        return age;
    }

    public void updateStatus(String status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public void addCrime(Crime crime) {
        crimes.add(crime);
    }

    public String getCriminalProfileSummary() {
        return fullName + " (" + aliasName + ") - " + status + " / " + riskLevel;
    }

    public int getCriminalId() { return criminalId; }
    public void setCriminalId(int criminalId) { this.criminalId = criminalId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getAliasName() { return aliasName; }
    public void setAliasName(String aliasName) { this.aliasName = aliasName; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; calculateAge(); }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getIdentityNumber() { return identityNumber; }
    public void setIdentityNumber(String identityNumber) { this.identityNumber = identityNumber; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public String getEyeColor() { return eyeColor; }
    public void setEyeColor(String eyeColor) { this.eyeColor = eyeColor; }
    public String getHairColor() { return hairColor; }
    public void setHairColor(String hairColor) { this.hairColor = hairColor; }
    public String getIdentifyingMarks() { return identifyingMarks; }
    public void setIdentifyingMarks(String identifyingMarks) { this.identifyingMarks = identifyingMarks; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getProvinceState() { return provinceState; }
    public void setProvinceState(String provinceState) { this.provinceState = provinceState; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getArrestStatus() { return arrestStatus; }
    public void setArrestStatus(String arrestStatus) { this.arrestStatus = arrestStatus; }
    public String getReleaseStatus() { return releaseStatus; }
    public void setReleaseStatus(String releaseStatus) { this.releaseStatus = releaseStatus; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<Crime> getCrimes() { return crimes; }
}
