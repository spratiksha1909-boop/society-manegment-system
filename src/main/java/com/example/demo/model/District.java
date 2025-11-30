package com.example.demo.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "district")
public class District {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // One district can have many talukas
    @OneToMany(mappedBy = "district", cascade = CascadeType.ALL)
    private List<Taluka> talukas;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Taluka> getTalukas() { return talukas; }
    public void setTalukas(List<Taluka> talukas) { this.talukas = talukas; }
}
