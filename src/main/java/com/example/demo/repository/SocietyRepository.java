package com.example.demo.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Society;
import java.util.List;

public interface SocietyRepository extends JpaRepository<Society, Long> {

    // Fetch societies by taluka ID
    List<Society> findByTaluka_Id(Long talukaId);

    // Fetch all societies with details to avoid N+1 queries
    @Override
    @EntityGraph(attributePaths = {"details"})
    List<Society> findAll();
}
