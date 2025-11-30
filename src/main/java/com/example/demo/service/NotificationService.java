package com.example.demo.service;

import com.example.demo.model.Tenant;
import com.example.demo.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.FileCopyUtils; 

import java.io.IOException;
import java.nio.charset.StandardCharsets; 
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class NotificationService {

    private final TenantRepository tenantRepository;
    private final ResourceLoader resourceLoader;

    @Autowired
    public NotificationService(TenantRepository tenantRepository, ResourceLoader resourceLoader) {
        this.tenantRepository = tenantRepository;
        this.resourceLoader = resourceLoader;
    }

    /**
     * Executes automatically every day at 9:00 AM.
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void scheduledRentReminderJob() {
        LocalDate reminderDate = LocalDate.now().plusDays(5);
        
        // Efficient lookup using the Repository method
        List<Tenant> tenantsToNotify = tenantRepository.findByDueDateAndRentAmountGreaterThan(reminderDate, 0.0);

        System.out.println("Scheduled Job: Checking rent for " + reminderDate + ". Found " + tenantsToNotify.size() + " tenants to notify.");

        String emailTemplate = loadEmailTemplate();
        
        for (Tenant tenant : tenantsToNotify) {
            String personalizedContent = createPersonalizedEmail(tenant, emailTemplate);
            
            // --- SIMULATING EMAIL SEND ---
            System.out.println("Simulating email send to: " + tenant.getEmail() + " for amount " + tenant.getRentAmount());
        }
    }

    /**
     * Corrected utility to safely load the raw HTML email template from the classpath (works when deployed as a JAR).
     */
    private String loadEmailTemplate() {
        try {
            // RELIABLE PATH: Loads resource from classpath
            Resource resource = resourceLoader.getResource("classpath:static/emails/rent_reminder_raw.html");
            
            byte[] fileBytes = FileCopyUtils.copyToByteArray(resource.getInputStream());
            return new String(fileBytes, StandardCharsets.UTF_8);
            
        } catch (IOException e) {
            System.err.println("CRITICAL ERROR: Failed to load email template. Check path: classpath:static/emails/rent_reminder_raw.html. Error: " + e.getMessage());
            e.printStackTrace();
            return "Email reminder template not found.";
        }
    }

    /**
     * Replaces placeholders in the raw template with actual data.
     */
    private String createPersonalizedEmail(Tenant tenant, String template) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        String formattedAmount = currencyFormat.format(tenant.getRentAmount());
        
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        String formattedDueDate = tenant.getDueDate().format(dateFormat);
        
        String paymentLink = "http://localhost:8080/rent-payments/pay/" + tenant.getId(); 
        
        return template
                .replace("[TENANT_NAME]", tenant.getName())
                .replace("[RENT_AMOUNT]", formattedAmount)
                .replace("[DUE_DATE]", formattedDueDate)
                .replace("[PAYMENT_LINK]", paymentLink);
    }
}