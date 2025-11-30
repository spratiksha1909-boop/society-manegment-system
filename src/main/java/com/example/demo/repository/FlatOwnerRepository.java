package com.example.demo.repository;

import com.example.demo.model.FlatOwner;
import com.example.demo.model.Society;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlatOwnerRepository extends JpaRepository<FlatOwner, Long> {

 // 🔑 FIX 1: Changed from findByEmail to findByOwnerEmail to match the entity field
 FlatOwner findByOwnerEmail(String email);

 // 🔑 FIX 2: Uses the relationship path (SocietyDetail -> Society)
List<FlatOwner> findBySocietyDetail_Society(Society society);

// This is fine, as SocietyDetailId matches the name of the relationship field getter
 Optional<FlatOwner> findBySocietyDetailId(Long societyDetailId);

@Modifying
@Transactional
// This also needs to match the entity property name
 void deleteByOwnerEmail(String email); // NOTE: Changed from deleteByEmail to deleteByOwnerEmail
}