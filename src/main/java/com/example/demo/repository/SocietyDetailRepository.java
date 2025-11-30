package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.SocietyDetail;
import com.example.demo.model.Society;
import java.util.List;

public interface SocietyDetailRepository extends JpaRepository<SocietyDetail, Long> {

    List<SocietyDetail> findBySociety(Society society);
}
