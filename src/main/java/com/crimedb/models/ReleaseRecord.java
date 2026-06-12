package com.crimedb.models;

import java.time.LocalDate;

public class ReleaseRecord {
    private int releaseId;
    private int criminalId;
    private LocalDate releaseDate;
    private String releaseReason;
    private int approvedBy;
    private String remarks;
}
