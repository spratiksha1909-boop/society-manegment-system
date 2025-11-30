package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    private String password;

    private String role = "USER"; // default role

    // Relationship with District
    @ManyToOne
    @JoinColumn(name = "district_id")
    private District district;

    // Relationship with Taluka
    @ManyToOne
    @JoinColumn(name = "taluka_id")
    private Taluka taluka;

    // Relationship with Society
    @ManyToOne
    @JoinColumn(name = "society_id")
    private Society society;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }

    public Taluka getTaluka() { return taluka; }
    public void setTaluka(Taluka taluka) { this.taluka = taluka; }

    public Society getSociety() { return society; }
    public void setSociety(Society society) { this.society = society; }
}
