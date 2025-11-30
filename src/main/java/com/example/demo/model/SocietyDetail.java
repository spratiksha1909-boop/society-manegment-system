package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "society_detail")
public class SocietyDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔑 FIX: Added explicit @Column annotations for safety
    @Column(name = "building_no") // Assuming column is named building_no in DB
    private String buildingNo;

    @Column(name = "floor_no") // Assuming column is named floor_no in DB
    private String floorNo;

    @Column(name = "room_no") // Assuming column is named room_no in DB
    private String roomNo;

    // Many-to-One relationship to Society
    @ManyToOne
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    // ✅ The fixed inverse side of the One-to-One relationship
    @OneToOne(mappedBy = "societyDetail", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private FlatOwner flatOwner; // Added FlatOwner field

    // Constructors
    public SocietyDetail() {}
    public SocietyDetail(String buildingNo, String floorNo, String roomNo, Society society) {
        this.buildingNo = buildingNo;
        this.floorNo = floorNo;
        this.roomNo = roomNo;
        this.society = society;
    }

    // Getters & Setters (No change needed here)
    public Long getId() { return id; }
    public String getBuildingNo() { return buildingNo; }
    public void setBuildingNo(String buildingNo) { this.buildingNo = buildingNo; }
    public String getFloorNo() { return floorNo; }
    public void setFloorNo(String floorNo) { this.floorNo = floorNo; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
    public Society getSociety() { return society; }
    public void setSociety(Society society) { this.society = society;
    }

    // 💡 FIX: Completed the getter method for 'flatOwner'
    public FlatOwner getFlatOwner() {
        return flatOwner; // Return the actual 'flatOwner' field
    }

    // 💡 SUGGESTION: Add a setter for 'flatOwner' for completeness
    public void setFlatOwner(FlatOwner flatOwner) {
        this.flatOwner = flatOwner;
    }
}