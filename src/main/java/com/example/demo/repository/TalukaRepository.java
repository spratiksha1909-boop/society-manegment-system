package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.example.demo.model.Taluka;

public interface TalukaRepository extends JpaRepository<Taluka, Long> {
    List<Taluka> findByDistrictId(Long districtId);
}
