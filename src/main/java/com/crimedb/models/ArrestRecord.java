package com.crimedb.models;

import java.time.LocalDate;

public class ArrestRecord {
    private int arrestId;
    private int criminalId;
    private int arrestingOfficerId;
    private LocalDate arrestDate;
    private String arrestLocation;
    private String reason;
    private String custodyStatus;
    private String notes;
}
