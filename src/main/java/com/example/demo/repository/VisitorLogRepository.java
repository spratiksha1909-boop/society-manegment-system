package com.example.demo.repository;

import com.example.demo.model.VisitorLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface VisitorLogRepository extends JpaRepository<VisitorLog, Long> {
    
    // ✅ THE FIX: Filters logs by societyId AND sorts them by newest timeIn first
    List<VisitorLog> findAllBySocietyIdOrderByTimeInDesc(Long societyId);

    // Existing method (can be kept)
    List<VisitorLog> findAllByOrderByTimeInDesc(); 

    // Existing checkout method
    @Transactional
    @Modifying
    @Query("UPDATE VisitorLog v SET v.timeOut = CURRENT_TIMESTAMP WHERE v.id = :logId")
    void recordTimeOut(@Param("logId") Long logId);
}