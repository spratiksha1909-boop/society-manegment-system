package com.example.demo.repository;

import com.example.demo.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional; // CRITICAL: Use Optional for safe lookups

public interface TenantRepository extends JpaRepository<Tenant, Long> {
    
    // 1. For the Controller/Service status lookup (MUST return Optional)
    Optional<Tenant> findByUsername(String username);

    // 2. For the NotificationService scheduled job
    List<Tenant> findByDueDateAndRentAmountGreaterThan(LocalDate dueDate, double minAmount);

    // 3. For Admin Due List (as used in your controller code)
    List<Tenant> findByRentAmountGreaterThan(double minAmount);
}