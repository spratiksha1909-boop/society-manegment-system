package com.example.demo.repository;


//File: com.example.demo.repository.MaintenanceBillRepository.java (Interface)

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import com.example.demo.model.MaintenanceBill; // Assuming your model is here

public interface MaintenanceBillRepository extends JpaRepository<MaintenanceBill, Long> {
 
 // Custom query to fetch bills and their related SocietyDetail in one go (Eager Loading)
 // The 'JOIN FETCH b.societyDetail' prevents the NullPointerException in the template
 @Query("SELECT b FROM MaintenanceBill b JOIN FETCH b.societyDetail")
 List<MaintenanceBill> findAllWithSocietyDetailEagerly();
}