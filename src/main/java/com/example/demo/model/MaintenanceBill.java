package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString; 
import java.time.LocalDate;

@Entity
@Table(name = "maintenance_bill")
@Data
@ToString(exclude = "societyDetail")
public class MaintenanceBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate billingMonth;
    private LocalDate dueDate;
    private String status;
    
    // Monetary fields using primitive 'double' (guarantees a non-null 0.0 value)
    private double commonAreaCharge;
    private double electricityCharge;
    private double waterCharge;
    private double parkingCharge;
    private double securityCharge;
    
    // CRITICAL FIX 1: Maps Java 'repairFundContribution' to DB column 'repair_fund'
    @Column(name = "repair_fund") 
    private double repairFundContribution; 
    
    private double housekeepingCharge;
    
    // CRITICAL FIX 2: Maps Java 'totalAmountDue' to DB column 'total_amount'
    @Column(name = "total_amount")
    private double totalAmountDue; 

    @ManyToOne(fetch = FetchType.LAZY)
    // CRITICAL FIX 3: Maps Java FK 'societyDetail' to the actual DB column 'flat_id'
    @JoinColumn(name = "flat_id", nullable = false) 
    private SocietyDetail societyDetail;
}