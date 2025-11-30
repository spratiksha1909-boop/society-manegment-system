package com.example.demo.model;

import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "taluka")
public class Taluka {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Many talukas belong to one district
    @ManyToOne
    @JoinColumn(name = "district_id", nullable = false)
    @JsonIgnore // Prevent recursion when sending Taluka JSON
    private District district;

    // One taluka can have many societies
    @OneToMany(mappedBy = "taluka", cascade = CascadeType.ALL)
    @JsonIgnore // Prevent recursion
    private List<Society> societies;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }

    public List<Society> getSocieties() { return societies; }
    public void setSocieties(List<Society> societies) { this.societies = societies; }
}
