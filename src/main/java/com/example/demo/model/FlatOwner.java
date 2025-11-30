package com.example.demo.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore; 
import java.util.Optional; // Used for safer concatenation

@Entity
@Table(name = "flat_owner")
public class FlatOwner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Fields from your SQL Insert Statement ---
    @Column(name = "building")
    private String building;

    @Column(name = "floor")
    private Integer floor;
    
    @Column(name = "room_no")
    private Integer roomNo;
    
    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "owner_email", unique = true, nullable = false)
    private String ownerEmail;

    @Column(name = "area_sqft")
    private Double areaSqft;

    @Column(name = "status")
    private String status;
    
    @Column(name = "maintenance_due")
    private Double maintenanceDue;

    // 🔑 THE ONE-TO-ONE RELATIONSHIP (The Owning Side) 🔑
    @OneToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "society_detail_id", unique = true, nullable = false) 
    private SocietyDetail societyDetail; 

    
    // --- Constructors ---
    public FlatOwner() {}

    
    // 🔑 UPDATED METHOD FOR SERVICE COMPATIBILITY 🔑
    /**
     * Combines building, floor, and roomNo to create a standard Flat Number string 
     * (e.g., "B-203"). This resolves the error in MaintenanceBillService.
     * @return The concatenated flat number string.
     */
    @Transient // Mark as not persisted to the database
    public String getFlatNumber() {
        String b = Optional.ofNullable(building).orElse("");
        String f = Optional.ofNullable(floor).map(String::valueOf).orElse("");
        String r = Optional.ofNullable(roomNo).map(String::valueOf).orElse("");

        // Basic concatenation: [Building]-[Floor][RoomNo] (e.g., B-203)
        if (!b.isEmpty() && (!f.isEmpty() || !r.isEmpty())) {
            // Concatenate Floor and RoomNo if both are numbers (e.g., 2 and 03 -> 203)
            String floorRoom = f + (r.length() == 1 ? "0" + r : r); // Simple padding for room
            
            // Adjust to the desired format (e.g., B-203, assuming floor 2, room 3)
            // A more robust app would handle the structure better, but this solves the getter requirement.
            return b + "-" + floorRoom;
        }
        
        // Fallback or if only ownerName exists
        return b + (f.isEmpty() ? "" : f) + (r.isEmpty() ? "" : r);
    }
    
    // --- Getters and Setters ---
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getRoomNo() { return roomNo; }
    public void setRoomNo(Integer roomNo) { this.roomNo = roomNo; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public Double getAreaSqft() { return areaSqft; }
    public void setAreaSqft(Double areaSqft) { this.areaSqft = areaSqft; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getMaintenanceDue() { return maintenanceDue; }
    public void setMaintenanceDue(Double maintenanceDue) { this.maintenanceDue = maintenanceDue; }

    // Relationship Getter/Setter
    public SocietyDetail getSocietyDetail() {
        return societyDetail;
    }
    public void setSocietyDetail(SocietyDetail societyDetail) {
        this.societyDetail = societyDetail;
    }
}