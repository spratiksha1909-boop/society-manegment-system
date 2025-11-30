package com.example.demo.model.dto;

import java.time.LocalDate;
import java.time.YearMonth; 
import org.springframework.format.annotation.DateTimeFormat;
import lombok.Data;

@Data
public class MaintenanceBillRequest {
 
    private Long societyDetailId;
 
    @DateTimeFormat(pattern = "yyyy-MM") 
    private YearMonth billingMonth; // Correct type for HTML type="month"

    private LocalDate dueDate; 
 
    // All charge fields correctly use the wrapper type Double
    private Double commonAreaCharge; 
    private Double electricityCharge;
    private Double waterCharge;
    private Double parkingCharge;
    private Double securityCharge;
    private Double repairFundContribution;
    private Double housekeepingCharge;
}