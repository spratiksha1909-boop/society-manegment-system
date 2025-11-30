package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.District;

public interface DistrictRepository extends JpaRepository<District, Long> {
    District findByName(String name);
}
