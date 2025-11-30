package com.example.demo.service;

import com.example.demo.model.MaintenanceBill;
import com.example.demo.model.SocietyDetail;
import com.example.demo.model.dto.MaintenanceBillRequest;
import com.example.demo.model.exception.PdfGenerationException;
import com.example.demo.model.exception.ResourceNotFoundException;
import com.example.demo.repository.MaintenanceBillRepository;
import com.example.demo.repository.SocietyDetailRepository;

// iText 7 Imports (Need to ensure all are present if you use the PDF logic)
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.UnitValue;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.borders.DashedBorder;


// Spring Imports
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Use Spring's Transactional

// Java Standard Imports
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.YearMonth; // <-- CRITICAL NEW IMPORT
import java.time.format.DateTimeFormatter;
import java.util.Optional;


@Service
public class MaintenanceBillService {

    // --- Injected Dependencies ---
    private final MaintenanceBillRepository billRepository;
    private final SocietyDetailRepository detailRepository; 

    // --- Configuration Variables ---
    @Value("${society.name:My Housing Society}")
    private String societyName;

    @Value("${society.admin.username:SystemAdmin}")
    private String generatedByAdmin;

    // --- Constants and Formatters ---
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("₹#,##0.00");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MMMM yyyy");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    
    public MaintenanceBillService(
        MaintenanceBillRepository billRepository, 
        SocietyDetailRepository detailRepository) {
        
        this.billRepository = billRepository;
        this.detailRepository = detailRepository;
    }
    
    // -------------------------------------------------------------------------
    //                              API / CRUD LOGIC 
    // -------------------------------------------------------------------------

    @Transactional
    public MaintenanceBill createNewBill(MaintenanceBillRequest request) {
        
        Optional<SocietyDetail> detailOptional = detailRepository.findById(request.getSocietyDetailId());

        if (detailOptional.isEmpty()) {
            throw new ResourceNotFoundException("Flat location not found for ID: " + request.getSocietyDetailId());
        }

        SocietyDetail detail = detailOptional.get();
        
        // --- CRITICAL FIX: Convert YearMonth from DTO to LocalDate for Entity ---
        // We cast because the DTO (MaintenanceBillRequest) is now expected to hold YearMonth
        YearMonth requestMonth = request.getBillingMonth();
        LocalDate billingDate = requestMonth.atDay(1); // Get the 1st of the month
        
        MaintenanceBill bill = new MaintenanceBill();
        bill.setSocietyDetail(detail);
        bill.setBillingMonth(billingDate); // Save the converted LocalDate to the entity
        
        
        // Use the new LocalDate for DueDate calculation
        if (request.getDueDate() != null) {
            bill.setDueDate(request.getDueDate());
        } else {
            // Default: Due date is the 10th day of the next month
            LocalDate defaultDueDate = billingDate 
                                             .plusMonths(1)
                                             .withDayOfMonth(10);
            bill.setDueDate(defaultDueDate);
        }
        
        bill.setStatus("PENDING"); 
        
        // CRITICAL FIX: Safe access for Double types, defaulting to 0.0 if null
        double common = (request.getCommonAreaCharge() != null ? request.getCommonAreaCharge() : 0.0);
        double electricity = (request.getElectricityCharge() != null ? request.getElectricityCharge() : 0.0);
        double water = (request.getWaterCharge() != null ? request.getWaterCharge() : 0.0);
        double parking = (request.getParkingCharge() != null ? request.getParkingCharge() : 0.0);
        double security = (request.getSecurityCharge() != null ? request.getSecurityCharge() : 0.0);
        double repair = (request.getRepairFundContribution() != null ? request.getRepairFundContribution() : 0.0);
        double housekeeping = (request.getHousekeepingCharge() != null ? request.getHousekeepingCharge() : 0.0);
        
        // Setting charges on the entity 
        bill.setCommonAreaCharge(common);
        bill.setElectricityCharge(electricity);
        bill.setWaterCharge(water);
        bill.setParkingCharge(parking);
        bill.setSecurityCharge(security);
        bill.setRepairFundContribution(repair);
        bill.setHousekeepingCharge(housekeeping);
        
        // Calculate total using the safe (non-null) local variables
        double total = common + electricity + water + parking + security + repair + housekeeping;
                       
        bill.setTotalAmountDue(total);
        
        return billRepository.save(bill);
    }
    
    // -------------------------------------------------------------------------
    //                         PDF GENERATION LOGIC (iText 7)
    // -------------------------------------------------------------------------

    public ByteArrayOutputStream generatePdfReceipt(Long billId) {
        MaintenanceBill bill = billRepository.findById(billId)
            .orElseThrow(() -> new ResourceNotFoundException("Bill not found for ID: " + billId));

        SocietyDetail detail = bill.getSocietyDetail();
        // Null check for FlatOwner access
        String memberName = detail != null && detail.getFlatOwner() != null ? detail.getFlatOwner().getOwnerName() : "N/A";
        String flatNo = detail != null ? detail.getBuildingNo() + "-" + detail.getRoomNo() : "N/A";

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        try (PdfWriter writer = new PdfWriter(outputStream);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) 
        {
            document.setMargins(40, 40, 40, 40);

            // 1. Title and Header
            document.add(new Paragraph("SOCIETY MAINTENANCE RECEIPT")
                .setFontSize(16).setBold().setTextAlignment(TextAlignment.CENTER));
            
            document.add(new Paragraph(societyName)
                .setFontSize(12).setTextAlignment(TextAlignment.CENTER).setMarginBottom(15));

            // 2. Member and Billing Details Table
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1.5f, 3.5f}))
                .setWidth(UnitValue.createPercentValue(100)).setBorder(new DashedBorder(ColorConstants.GRAY, 0.5f));

            addInfoCell(infoTable, "Member Name:", memberName);
            addInfoCell(infoTable, "Flat No:", flatNo);
            
            // CRITICAL: Ensure this formatting handles LocalDate (the entity type)
            document.add(new Paragraph("Billing Month is: " + bill.getBillingMonth().format(MONTH_FORMATTER))); 
            
            addInfoCell(infoTable, "Billing Month:", bill.getBillingMonth() != null ? bill.getBillingMonth().format(MONTH_FORMATTER) : "N/A");
            addInfoCell(infoTable, "Generated By:", generatedByAdmin);
            
            document.add(infoTable.setMarginBottom(15));

            // 3. Charges Breakdown Table
            Table breakdownTable = new Table(UnitValue.createPercentArray(new float[]{3f, 1f})).setWidth(UnitValue.createPercentValue(100));

            addBreakdownHeader(breakdownTable, "Charge Head");
            addBreakdownHeader(breakdownTable, "Amount Due");

            // --- PDF LINE ITEMS - Direct Access to primitive double ---
            addLineItem(breakdownTable, "Common Area", bill.getCommonAreaCharge());
            addLineItem(breakdownTable, "Electricity", bill.getElectricityCharge());
            addLineItem(breakdownTable, "Water", bill.getWaterCharge());
            addLineItem(breakdownTable, "Parking", bill.getParkingCharge());
            addLineItem(breakdownTable, "Security", bill.getSecurityCharge());
            addLineItem(breakdownTable, "Repair Fund", bill.getRepairFundContribution());
            addLineItem(breakdownTable, "Housekeeping", bill.getHousekeepingCharge());

            addTotalRow(breakdownTable, "TOTAL AMOUNT DUE", bill.getTotalAmountDue());
            // --------------------------------

            document.add(breakdownTable.setMarginBottom(15));


            // 4. Status and Signature Footer
            document.add(new Paragraph(String.format("Due Date: %s", bill.getDueDate() != null ? bill.getDueDate().format(DATE_FORMATTER) : "N/A"))
                .setBold().setFontSize(10));
                
            document.add(new Paragraph(String.format("Status: %s", bill.getStatus() != null ? bill.getStatus() : "N/A"))
                .setBold().setFontSize(10).setFontColor(ColorConstants.RED)); 

            document.add(new Paragraph("\nSignature: ______________________").setMarginTop(30));

        } catch (Exception e) {
            // Ensure you have a custom exception class for clarity
            throw new PdfGenerationException("Error generating iText 7 PDF document for Bill ID: " + billId, e); 
        }

        return outputStream;
    }

    // --- iText 7 PDF Helper Methods (All correct and required) ---
    
    private BigDecimal toBigDecimal(double value) {
        return BigDecimal.valueOf(value);
    }

    private void addInfoCell(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setBold().setFontSize(10))
            .setBorder(Border.NO_BORDER).setPadding(3)
            .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(240, 240, 240)));
            
        table.addCell(new Cell().add(new Paragraph(value).setFontSize(10))
            .setBorder(Border.NO_BORDER).setPadding(3));
    }

    private void addBreakdownHeader(Table table, String text) {
        table.addCell(new Cell()
            .add(new Paragraph(text).setBold().setFontSize(10))
            .setTextAlignment(TextAlignment.CENTER)
            .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(200, 200, 200))
            .setPadding(5));
    }

    private void addLineItem(Table table, String description, double amount) {
        addLineItem(table, description, toBigDecimal(amount));
    }
    
    private void addLineItem(Table table, String description, BigDecimal amount) {
        table.addCell(new Cell().add(new Paragraph(description).setFontSize(9))
            .setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 0.5f)).setPadding(3));
            
        table.addCell(new Cell().add(new Paragraph(CURRENCY_FORMAT.format(amount)).setFontSize(9))
            .setTextAlignment(TextAlignment.RIGHT)
            .setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 0.5f)).setPadding(3));
    }

    private void addTotalRow(Table table, String description, double amount) {
        addTotalRow(table, description, toBigDecimal(amount));
    }
    
    private void addTotalRow(Table table, String description, BigDecimal amount) {
        table.addCell(new Cell()
            .add(new Paragraph(description).setBold().setFontSize(10))
            .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(220, 220, 220))
            .setBorder(new SolidBorder(ColorConstants.BLACK, 1f)).setPadding(5));
            
        table.addCell(new Cell()
            .add(new Paragraph(CURRENCY_FORMAT.format(amount)).setBold().setFontSize(10))
            .setTextAlignment(TextAlignment.RIGHT)
            .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(220, 220, 220))
            .setBorder(new SolidBorder(ColorConstants.BLACK, 1f)).setPadding(5));
    }
}