package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "attendees")
public class Attendee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attendeeId;

    @ManyToOne(fetch = FetchType.LAZY) // Link to Event entity
    @JoinColumn(name = "event_id", nullable = false)
    private Event event; 

    private String name;
    private String email;
    private String status = "Registered"; // e.g., "Registered", "Paid", "Cancelled"

    // --- Constructors ---
    public Attendee() {}

    // --- Getters and Setters ---
    public Long getAttendeeId() { return attendeeId; }
    public void setAttendeeId(Long attendeeId) { this.attendeeId = attendeeId; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}