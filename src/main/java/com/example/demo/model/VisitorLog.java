package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "visitor_log")
public class VisitorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Core Visitor Fields ---
    private String visitorName;
    private String mobileNumber;
    private String flatNumber;
    private String reason;
    private String photoFilename; 

    // --- Mandatory Society ID Field (THE FIX) ---
    @Column(name = "society_id", nullable = false) 
    private Long societyId; // 💡 ADDED FIELD

    // --- Time Stamps ---
    private LocalDateTime timeIn;
    private LocalDateTime timeOut; 

    // Constructor sets timeIn automatically
    public VisitorLog() {
        this.timeIn = LocalDateTime.now();
    }

    // =======================================================
    // --- GETTERS AND SETTERS ---
    // =======================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVisitorName() { return visitorName; }
    public void setVisitorName(String visitorName) { this.visitorName = visitorName; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getFlatNumber() { return flatNumber; }
    public void setFlatNumber(String flatNumber) { this.flatNumber = flatNumber; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getPhotoFilename() { return photoFilename; }
    public void setPhotoFilename(String photoFilename) { this.photoFilename = photoFilename; }

    public LocalDateTime getTimeIn() { return timeIn; }
    public void setTimeIn(LocalDateTime timeIn) { this.timeIn = timeIn; }

    public LocalDateTime getTimeOut() { return timeOut; }
    public void setTimeOut(LocalDateTime timeOut) { this.timeOut = timeOut; } // Changed to setTimeOut for consistency

    // --- GETTER AND SETTER FOR societyId (THE FIX) ---
    public Long getSocietyId() { 
        return societyId; 
    }

    // 💡 This method resolves the "setSocietyId(Long) is undefined" compilation error
    public void setSocietyId(Long societyId) { 
        this.societyId = societyId; 
    }
}