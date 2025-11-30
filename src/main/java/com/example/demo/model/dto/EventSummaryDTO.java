package com.example.demo.model.dto;

import java.time.LocalDateTime;

public class EventSummaryDTO {
    private Long eventId;
    private String title;
    private LocalDateTime eventDate;
    private Integer capacity;
    private Boolean isPublished;
    private Long totalRegistrations;

    // --- Constructor to map Object[] from Repository (as previously defined) ---
    public EventSummaryDTO(Long eventId, String title, LocalDateTime eventDate, 
                           Integer capacity, Boolean isPublished, Long totalRegistrations) {
        this.eventId = eventId;
        this.title = title;
        this.eventDate = eventDate;
        this.capacity = capacity;
        this.isPublished = isPublished;
        this.totalRegistrations = totalRegistrations;
    }

    // --- Getters (Required for Thymeleaf access) ---
    public Long getEventId() { return eventId; }
    public String getTitle() { return title; }
    public LocalDateTime getEventDate() { return eventDate; }
    public Integer getCapacity() { return capacity; }
    public Boolean getIsPublished() { return isPublished; }
    public Long getTotalRegistrations() { return totalRegistrations; }
}