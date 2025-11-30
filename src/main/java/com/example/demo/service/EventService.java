package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile; 

import com.example.demo.model.Attendee;
import com.example.demo.model.Event;
import com.example.demo.model.dto.EventSummaryDTO;
import com.example.demo.repository.AttendeeRepository;
import com.example.demo.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.sql.Timestamp; 
import java.math.BigInteger;
import java.io.IOException; 
import java.nio.file.Files; 
import java.nio.file.Path; 
import java.nio.file.Paths; 
import java.nio.file.StandardCopyOption;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private AttendeeRepository attendeeRepository;

    // ------------------------------------------------------------------
    // 1. DASHBOARD: Get Summary (FIXED TYPE CASTING)
    // ------------------------------------------------------------------
    /**
     * Retrieves the summary data for the Admin Dashboard, including registration counts.
     */
    public List<EventSummaryDTO> getDashboardSummary() {
        // Retrieve raw data from the custom JPA query
        List<Object[]> results = eventRepository.findEventSummary();

        // Map the results (Object[]) into the cleaner DTO list
        return results.stream()
                .map(obj -> {
                    // 1. Handle Event Date Casting (Timestamp/LocalDateTime)
                    LocalDateTime eventDateTime = null;
                    if (obj[2] != null) {
                        if (obj[2] instanceof Timestamp) {
                            eventDateTime = ((Timestamp) obj[2]).toLocalDateTime();
                        } else if (obj[2] instanceof LocalDateTime) {
                            eventDateTime = (LocalDateTime) obj[2];
                        }
                    }
                    
                    // 2. Handle Registration Count Casting (BigInteger/Long)
                    Long totalRegistrations = 0L;
                    if (obj[5] != null) {
                        if (obj[5] instanceof BigInteger) {
                             totalRegistrations = ((BigInteger) obj[5]).longValue();
                        } else if (obj[5] instanceof Long) {
                             totalRegistrations = (Long) obj[5];
                        } else if (obj[5] instanceof Number) { 
                             totalRegistrations = ((Number) obj[5]).longValue();
                        }
                    }

                    // Call the DTO constructor.
                    return new EventSummaryDTO(
                        (Long) obj[0],                         // eventId
                        (String) obj[1],                       // title
                        eventDateTime,                         // eventDate 
                        (Integer) obj[3],                      // capacity
                        (Boolean) obj[4],                      // isPublished
                        totalRegistrations                     // totalRegistrations 
                    );
                })
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------
    // 2. EVENT CRUD Operations
    // ------------------------------------------------------------------

    /**
     * Creates a new Event.
     */
    @Transactional
    public Event createEvent(Event event) {
        return eventRepository.save(event);
    }

    /**
     * Updates an existing Event.
     */
    @Transactional
    public Event updateEvent(Long eventId, Event updatedEvent) {
        return eventRepository.findById(eventId).map(event -> {
            // Update fields from the incoming object
            event.setTitle(updatedEvent.getTitle());
            event.setDescription(updatedEvent.getDescription());
            event.setEventDate(updatedEvent.getEventDate());
            event.setLocation(updatedEvent.getLocation());
            event.setCapacity(updatedEvent.getCapacity());
            event.setIsPublished(updatedEvent.getIsPublished());
            return eventRepository.save(event);
        }).orElseThrow(() -> new RuntimeException("Event not found with ID: " + eventId));
    }

    /**
     * Deletes an Event.
     */
    @Transactional
    public void deleteEvent(Long eventId) {
        // This is the method called by your controller to delete the record.
        eventRepository.deleteById(eventId);
    }
    
    // ------------------------------------------------------------------
    // NEW CRITICAL METHOD (Fixes SpringEL Null Error)
    // ------------------------------------------------------------------
    /**
     * Retrieves a single event by ID. Used by the Event Details view.
     */
	public Event getEventById(Long eventId) {
		// THIS IS THE CORRECT IMPLEMENTATION. IT THROWS AN EXCEPTION IF NOT FOUND.
		return eventRepository.findById(eventId)
	        .orElseThrow(() -> new RuntimeException("Event not found with ID: " + eventId));
	}


    // ------------------------------------------------------------------
    // 3. EVENT PHOTO UPLOAD LOGIC
    // ------------------------------------------------------------------

    public void saveEventPhoto(Long eventId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("Cannot upload empty file.");
        }

        // 1. Define where the file should be saved 
        String uploadDir = "events-photos/";
        
        // Use java.nio.file.Paths
        Path uploadPath = Paths.get(uploadDir);
        
        // 2. Create directory if it doesn't exist (using java.nio.file.Files)
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // 3. Generate a unique file name 
        String originalFilename = file.getOriginalFilename();
        // Handle case where originalFilename might be null or empty
        String fileExtension = "";
        if (originalFilename != null && originalFilename.lastIndexOf(".") != -1) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String fileName = eventId + "-" + System.currentTimeMillis() + fileExtension;
        
        // 4. Save the file to the file system
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 5. Update the Event entity with the path
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found."));

        // Save the relative path to the database
        event.setPhotoPath(uploadDir + fileName); 
        eventRepository.save(event);
    }
    
    // ------------------------------------------------------------------
    // 4. ATTENDEE MANAGEMENT (User Edit)
    // ------------------------------------------------------------------

    /**
     * Retrieves all attendees for a specific event.
     */
    public List<Attendee> getAttendeesForEvent(Long eventId) {
        return attendeeRepository.findByEvent_EventId(eventId);
    }

    /**
     * Updates an attendee's details (name, email, status).
     */
    @Transactional
    public Attendee updateAttendee(Long attendeeId, String name, String email, String status) {
        return attendeeRepository.findById(attendeeId).map(attendee -> {
            // Only update fields that are provided (not null)
            if (name != null) attendee.setName(name);
            if (email != null) attendee.setEmail(email);
            if (status != null) attendee.setStatus(status);

            return attendeeRepository.save(attendee);
        }).orElseThrow(() -> new RuntimeException("Attendee not found with ID: " + attendeeId));
    }
}