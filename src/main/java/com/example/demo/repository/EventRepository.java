package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Event;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Custom query to get the Dashboard Summary: Event details + Attendee Count
    @Query("SELECT e.eventId, e.title, e.eventDate, e.capacity, e.isPublished, COUNT(a.attendeeId) " +
           "FROM Event e LEFT JOIN Attendee a ON e.eventId = a.event.eventId " +
           "GROUP BY e.eventId, e.title, e.eventDate, e.capacity, e.isPublished " + // Include all non-aggregated columns
           "ORDER BY e.eventDate DESC")
    List<Object[]> findEventSummary();
}