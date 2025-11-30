package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data; 
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

// Import the related entity classes
import com.example.demo.model.District; 
import com.example.demo.model.Taluka; 
import com.example.demo.model.SocietyDetail; 

@Entity
@Table(name = "society")
@Data // Ensures getters/setters are automatically available
public class Society {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // EXISTING: Relationship to Taluka
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taluka_id", nullable = false)
    @JsonIgnore
    private Taluka taluka;
    
    // FIX: Add the relationship to District
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id", nullable = false) 
    @JsonIgnore
    private District district; // <-- FIX is complete, assuming 'District' is imported

    // One-to-many relationship to SocietyDetail
    @OneToMany(mappedBy = "society", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SocietyDetail> details = new ArrayList<>();

    // Lombok's @Data generates getDistrict() and setDistrict().
}